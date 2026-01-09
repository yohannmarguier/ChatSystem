package fr.insa.chatsystem;

import fr.insa.chatsystem.db.ContactRepository;
import fr.insa.chatsystem.db.MessageRepository;
import fr.insa.chatsystem.db.SQLiteDatabase;
import fr.insa.chatsystem.db.controllers.ChatroomController;
import fr.insa.chatsystem.db.models.Contact;
import fr.insa.chatsystem.db.models.Direction;
import fr.insa.chatsystem.db.models.Message;
import fr.insa.chatsystem.db.models.Reaction;
import fr.insa.chatsystem.gui.api.*;
import fr.insa.chatsystem.gui.app.GuiBootstrap;
import fr.insa.chatsystem.gui.impl.SwingGuiFacade;
import fr.insa.chatsystem.net.discovery.core.NetworkDiscoverer;
import fr.insa.chatsystem.net.discovery.models.ContactList;
import fr.insa.chatsystem.net.discovery.models.User;
import fr.insa.chatsystem.net.messaging.Messenger;
import fr.insa.chatsystem.net.messaging.events.MessagingEventManager;
import fr.insa.chatsystem.net.messaging.events.MessagingListener;
import fr.insa.chatsystem.net.messaging.models.ImageMsg;
import fr.insa.chatsystem.net.messaging.models.ReactionMsg;
import fr.insa.chatsystem.net.messaging.models.TextMsg;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;

public class GuiApp implements MessagingListener, ContactList.Listener{

    private final Map<String, String> myReactions = new HashMap<>();
    private javax.swing.Timer incomingTimer;

    private GuiBootstrap bootstrap = new GuiBootstrap();
    private GuiFacade gui = new SwingGuiFacade(bootstrap);

    private final Messenger messenger = new Messenger(ContactList.getInstance());
    private NetworkDiscoverer discoverer;
    private User hostUser;

    private final static int DiscoveryPort = 9999;
    private final Logger LOG = LogManager.getLogger(GuiApp.class);

    private SQLiteDatabase database;
    private ContactRepository contactRepository;
    private MessageRepository messageRepository;
    private MessagingEventManager eventManager;
    private ChatroomController chatroomController;

    private static SQLiteDatabase initDatabase() {
        try {
            return new SQLiteDatabase();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize SQLite database", e);
        }
    }

    public GuiApp(){
        messenger.subscribe(this);
        database = initDatabase();
        contactRepository = new ContactRepository(database);
        messageRepository = new MessageRepository(database);
        eventManager = new MessagingEventManager();
        chatroomController = new ChatroomController(
                messenger,
                contactRepository,
                messageRepository
        );
    }

    private void loadAllConversations(){
        List<Contact> contacts = contactRepository.findAll();

        for(Contact c : contacts){
            //Message lastMessageFromC = messageRepository.getLastMessageFrom(c);
            //LocalDateTime localDateTime = lastMessageFromC.getTimestamp();

            gui.apply(new GuiUpdate.ConversationUpserted(
                    new ConversationSummaryUI(
                            c.getUserId().toString(),
                            c.getUsername(),
                            "PAS IMPLEMENTER",
                            Instant.now(),
                            0
                    )
            ));
        }
    }

    private static final Path UUID_PATH = Paths.get("uuid.txt");

    private static UUID loadOrCreateUUID() {
        try {
            if (Files.exists(UUID_PATH)) {
                return UUID.fromString(Files.readString(UUID_PATH).trim());
            }

            UUID uuid = UUID.randomUUID();
            Files.writeString(UUID_PATH, uuid.toString());
            return uuid;

        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalStateException("Unable to load or create client UUID", e);
        }
    }


    private void loadConversationMessagesFrom(UUID conversationID){
        List<Message> messages = messageRepository.findConversationWithUser(conversationID);

        for(Message msg : messages){
            ArrayList<ReactionUI> reacts = new ArrayList<>();
            reacts.add(new ReactionUI(msg.getReaction().getEmoji(), 1));
            gui.apply(new GuiUpdate.MessageAppended(
                    conversationID.toString(),
                    new MessageUI(
                            String.valueOf(msg.getId()),
                            conversationID.toString(),
                            msg.getDirection().equals(Direction.SENT),
                            Instant.now(),
                            MessageType.TEXT,
                            msg.getContent(),
                            null,
                            true,
                            null,
                            reacts,
                            msg.getReaction().getEmoji()
                    )
            ));
        }

    }

    public void run(String[] args){
        gui.setActionHandler(action -> {
            System.out.println("[GUI ACTION] " + action);
            switch(action){
                case GuiAction.Connect c -> {
                    if (c.requestedPseudo().isBlank()) {
                        gui.apply(new GuiUpdate.ConnectionStateChanged(ConnectionState.ERROR, "Pseudo required"));
                        return;
                    }

                    InetAddress localIp = findLocalIpv4()
                            .orElseThrow(() -> new IllegalStateException(
                                    "No suitable IPv4 address found (non-loopback)."));
                    hostUser = new User(loadOrCreateUUID(), c.requestedPseudo(), User.Type.HOST, localIp, 9999);
                    discoverer = new NetworkDiscoverer(hostUser, LOG);

                    boolean isConnected = discoverer.connectAs(hostUser.getPseudo());
                    if(!isConnected){
                        gui.apply(new GuiUpdate.ConnectionStateChanged(ConnectionState.ERROR, "Pseudo is already used"));
                        return;
                    }

                    gui.apply(new GuiUpdate.ConnectionStateChanged(ConnectionState.CONNECTED, "Connection succeed with "+ hostUser.getPseudo()));

                    loadAllConversations();
                    return;
                }
                case GuiAction.Disconnect d-> {
                    System.out.println("=> Core received Disconnect. (stop networking / cleanup here)");
                    if (incomingTimer != null) {
                        incomingTimer.stop();
                        incomingTimer = null;
                    }
                    System.out.println("=> Core received Disconnect. (stop networking / cleanup here)");
                    discoverer.disconnect();
                    return;
                }
                case GuiAction.SendText t ->{
                    // creation of the message
                    String msgId = "local-" + System.nanoTime();
                    gui.apply(new GuiUpdate.MessageAppended(
                            t.conversationId(),
                            textMsg(msgId, t.conversationId(), true, t.text(), false, null)
                    ));

                    // sending of the message
                    boolean succeed = messenger.sendMessage(UUID.fromString(t.conversationId()), t.text());

                    // display the success or the fail
                    if(succeed){
                        gui.apply(new GuiUpdate.MessageDeliveryUpdated(
                                t.conversationId(),
                                msgId,
                                true,
                                null
                        ));
                    }else{
                        gui.apply(new GuiUpdate.MessageDeliveryUpdated(
                                t.conversationId(),
                                msgId,
                                false,
                                "Network Error"
                        ));
                    }

                    // maj de la conv.
                    gui.apply(new GuiUpdate.ConversationUpserted(
                            new ConversationSummaryUI(t.conversationId(), "A IMPLEMENTER",
                                    "[image]", Instant.now(), 0)
                    ));
                }
                case GuiAction.SendImage i -> {
                    //creation of the image
                    String msgId = "img-" + System.nanoTime();

                    gui.apply(new GuiUpdate.MessageAppended(
                            i.conversationId(),
                            imageMsg(msgId, i.conversationId(), true, i.fileRef(), false, null)
                    ));

                    // sending of the message
                    boolean succeed = messenger.sendImage(UUID.fromString(i.conversationId()), null);

                    // display the success or the fail
                    if(succeed){
                        gui.apply(new GuiUpdate.MessageDeliveryUpdated(
                                i.conversationId(),
                                msgId,
                                true,
                                null
                        ));
                    }else{
                        gui.apply(new GuiUpdate.MessageDeliveryUpdated(
                                i.conversationId(),
                                msgId,
                                false,
                                "Network Error"
                        ));
                    }

                    //maj de la conv
                    gui.apply(new GuiUpdate.ConversationUpserted(
                            new ConversationSummaryUI(i.conversationId(), "A implementer",
                                    "[image]", Instant.now(), 0)
                    ));
                }
                case GuiAction.SetReaction r -> {
                    String key = r.conversationId() + "::" + r.messageId();

                    // Map<String, String> myReactions = new HashMap<>();
                    String prev = myReactions.get(key);

                    boolean succeed = messenger.reactToMsg(UUID.fromString(r.conversationId()), Integer.parseInt(r.messageId()), r.emojiOrNull());
                    if(succeed){
                        if (r.emojiOrNull() == null) myReactions.remove(key);
                        else myReactions.put(key, r.emojiOrNull());

                        // Rebuild counts (only "me" in this test)
                        Map<String, Integer> counts = new LinkedHashMap<>();
                        String now = myReactions.get(key);
                        if (now != null) counts.put(now, 1);

                        List<ReactionUI> list = counts.entrySet().stream()
                                .map(e -> new ReactionUI(e.getKey(), e.getValue()))
                                .toList();
                        gui.apply(new GuiUpdate.MessageReactionsUpdated(
                                r.conversationId(),
                                r.messageId(),
                                list,
                                now
                        ));
                    }
                }


                case GuiAction.SelectConversation c-> {
                    gui.apply(new GuiUpdate.ConversationSelected(c.conversationId()));
                    loadConversationMessagesFrom(UUID.fromString(c.conversationId()));
                    return;
                }
            }
        });
        gui.start();
    }

    private Optional<InetAddress> findLocalIpv4() {
        try {
            Enumeration<NetworkInterface> ifaces = NetworkInterface.getNetworkInterfaces();
            if (ifaces == null) return Optional.empty();

            List<InetAddress> candidates = new ArrayList<>();

            while (ifaces.hasMoreElements()) {
                NetworkInterface ni = ifaces.nextElement();

                // Filter out interfaces that should not be used for peer discovery.
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) continue;

                // Gather IPv4 addresses.
                for (InetAddress addr : Collections.list(ni.getInetAddresses())) {
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        candidates.add(addr);
                    }
                }
            }

            // Prefer private LAN addresses first (more likely to be reachable by peers).
            return candidates.stream()
                    .filter(InetAddress::isSiteLocalAddress)
                    .findFirst()
                    .or(() -> candidates.stream().findFirst());

        } catch (SocketException e) {
            LOG.error("Failed to enumerate network interfaces", e);
            return Optional.empty();
        }

    }

    private static MessageUI textMsg(
            String msgId,
            String convId,
            boolean isMine,
            String text,
            boolean delivered,
            String failReason
    ) {
        return new MessageUI(
                msgId,
                convId,
                isMine,
                Instant.now(),
                MessageType.TEXT,
                text,
                null,
                delivered,
                failReason,
                List.of(),
                null
        );
    }

    private static MessageUI imageMsg(
            String msgId,
            String convId,
            boolean isMine,
            String fileRef,
            boolean delivered,
            String failReason
    ) {
        return new MessageUI(
                msgId,
                convId,
                isMine,
                Instant.now(),
                MessageType.IMAGE,
                null,
                fileRef,
                delivered,
                failReason,
                List.of(),
                null
        );
    }

    @Override
    public void onTextMessageReceived(TextMsg msg) {
        gui.apply(
                new GuiUpdate.MessageAppended(
                        msg.getOwner().toString(),
                        textMsg(
                                UUID.randomUUID().toString(),
                                msg.getOwner().toString(),
                                false,
                                msg.getContent(),
                                true,
                                null
                        )
                )
        );
    }

    @Override
    public void onReaction(ReactionMsg msg) {
    }

    @Override
    public void onReactionReceived(UUID senderId, long messageId, Reaction reaction) {
        String key = senderId+"::" +messageId;

        // Map<String, String> myReactions = new HashMap<>();
        String prev = myReactions.get(key);


        if (reaction == null) myReactions.remove(key);
        else myReactions.put(key, reaction.getEmoji());

        // Rebuild counts (only "me" in this test)
        Map<String, Integer> counts = new LinkedHashMap<>();
        String now = myReactions.get(key);
        if (now != null) counts.put(now, 1);

        List<ReactionUI> list = counts.entrySet().stream()
                .map(e -> new ReactionUI(e.getKey(), e.getValue()))
                .toList();
        gui.apply(new GuiUpdate.MessageReactionsUpdated(
                senderId.toString(),
                String.valueOf(messageId),
                list,
                now
        ));

    }

    @Override
    public void onImageReceived(ImageMsg msg) {

    }

    @Override
    public void onUserAdded(User user) {
        gui.apply(new GuiUpdate.ConversationUpserted(
                new ConversationSummaryUI(
                        user.getID().toString(),
                        user.getPseudo(),
                        "PAS IMPLEMENTER",
                        Instant.now(),
                        0
                )
        ));
    }

    @Override
    public void onUserRemoved() {

    }

    @Override
    public void onPseudoChange() {

    }
}
