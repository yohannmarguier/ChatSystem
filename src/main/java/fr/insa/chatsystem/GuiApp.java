//package fr.insa.chatsystem;
//
//import fr.insa.chatsystem.db.api.DBFacade;
//import fr.insa.chatsystem.db.models.*;
//import fr.insa.chatsystem.gui.api.*;
//import fr.insa.chatsystem.gui.app.GuiBootstrap;
//import fr.insa.chatsystem.gui.impl.SwingGuiFacade;
//import fr.insa.chatsystem.net.discovery.core.NetworkDiscoverer;
//import fr.insa.chatsystem.net.discovery.models.ContactList;
//import fr.insa.chatsystem.net.discovery.models.User;
//import fr.insa.chatsystem.net.messaging.api.Messenger;
//import fr.insa.chatsystem.net.messaging.events.MessagingListener;
//import fr.insa.chatsystem.net.messaging.models.ImageMsg;
//import fr.insa.chatsystem.net.messaging.models.ReactionMsg;
//import fr.insa.chatsystem.net.messaging.models.TextMsg;
//import org.apache.logging.log4j.LogManager;
//import org.apache.logging.log4j.Logger;
//
//import java.io.BufferedReader;
//import java.io.IOException;
//import java.io.InputStreamReader;
//import java.net.Inet4Address;
//import java.net.InetAddress;
//import java.net.NetworkInterface;
//import java.net.SocketException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.sql.SQLException;
//import java.time.Instant;
//import java.util.*;
//
//public class GuiApp implements MessagingListener, ContactList.Listener{
//
//    private final Map<String, String> myReactions = new HashMap<>();
//    private javax.swing.Timer incomingTimer;
//
//    private GuiBootstrap bootstrap = new GuiBootstrap();
//    private GuiFacade gui = new SwingGuiFacade(bootstrap);
//
//
//    private final Messenger messenger = new Messenger(ContactList.getInstance());
//    private NetworkDiscoverer discoverer;
//    private DBFacade db;
//    private User hostUser;
//
//    private final static int DiscoveryPort = 8888;
//    private final Logger LOG = LogManager.getLogger(GuiApp.class);
//
//    private Chatroom selectedChatroom;
//
//    public GuiApp(String session) throws SQLException {
//        messenger.subscribe(this);
//        ContactList.getInstance().subscribe(this);
//        selectedChatroom = null;
//        try {
//            this.db = new DBFacade(messenger, session);
//        } catch (SQLException e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    private void loadAllConversations(){
//        List<Contact> contacts = db.getAllContacts();
//
//        for(Contact c : contacts){
//            //Message lastMessageFromC = messageRepository.getLastMessageFrom(c);
//            //LocalDateTime localDateTime = lastMessageFromC.getTimestamp();
//
//            gui.apply(new GuiUpdate.ConversationUpserted(
//                    new ConversationSummaryUI(
//                            c.getUserId().toString(),
//                            c.getUsername(),
//                            "PAS IMPLEMENTER",
//                            Instant.now(),
//                            0
//                    )
//            ));
//        }
//    }
//
//    private static final Path UUID_PATH = Paths.get("uuid.txt");
//
//    private static UUID loadOrCreateUUID(String session) {
//        Path uuidPath = Paths.get("uuid"+ session +".txt");
//        try {
//            if (Files.exists(uuidPath)) {
//                return UUID.fromString(Files.readString(uuidPath).trim());
//            }
//
//            UUID uuid = UUID.randomUUID();
//            Files.writeString(uuidPath, uuid.toString());
//            return uuid;
//
//        } catch (IOException | IllegalArgumentException e) {
//            throw new IllegalStateException("Unable to load or create client UUID", e);
//        }
//    }
//
//
//    private void loadConversationMessagesFrom(UUID conversationID){
//        List<Message> messages = db.getChatroom(conversationID).getMessages();
//
//        for(Message msg : messages){
//            ArrayList<ReactionUI> reacts = new ArrayList<>();
//            String myReactionEmojiOrNull = null;
//            if (msg.getReaction() != Reaction.NONE) {
//                reacts.add(new ReactionUI(msg.getReaction().getEmoji(), 1));
//                myReactionEmojiOrNull = msg.getReaction().getEmoji();
//            }
//            gui.apply(new GuiUpdate.MessageAppended(
//                    conversationID.toString(),
//                    new MessageUI(
//                            String.valueOf(msg.getId()),
//                            conversationID.toString(),
//                            msg.getDirection().equals(Direction.SENT),
//                            Instant.now(),
//                            MessageType.TEXT,
//                            msg.getContent(),
//                            null,
//                            true,
//                            null,
//                            reacts,
//                            myReactionEmojiOrNull
//                    )
//            ));
//        }
//
//    }
//
//    public void run(String session){
//        gui.setActionHandler(action -> {
//            System.out.println("[GUI ACTION] " + action);
//            switch(action){
//                case GuiAction.Connect c -> {
//
//                    if (c.requestedPseudo().isBlank()) {
//                        gui.apply(new GuiUpdate.ConnectionStateChanged(ConnectionState.ERROR, "Pseudo required"));
//                        return;
//                    }
//
//                    InetAddress localIp = findLocalIpv4()
//                            .orElseThrow(() -> new IllegalStateException(
//                                    "No suitable IPv4 address found (non-loopback)."));
//                    hostUser = new User(loadOrCreateUUID(session), c.requestedPseudo(), User.Type.HOST, localIp, DiscoveryPort);
//                    discoverer = new NetworkDiscoverer(hostUser, LOG, DiscoveryPort);
//
//                    boolean isConnected = discoverer.connectAs(hostUser.getPseudo());
//                    if(!isConnected){
//                        gui.apply(new GuiUpdate.ConnectionStateChanged(ConnectionState.ERROR, "Pseudo is already used"));
//                        discoverer.close();
//                        return;
//                    }
//
//                    gui.apply(new GuiUpdate.ConnectionStateChanged(ConnectionState.CONNECTED, "Connection succeed with "+ hostUser.getPseudo()));
//
//                    List<User> users = ContactList.getInstance().getConnectedUsers();
//                    List<Contact> contacts = new ArrayList<>();
//                    for(User u : users){
//                        contacts.add(new Contact(u.getID(), u.getPseudo()));
//                    }
//                    db.updateDB(contacts);
//                    loadAllConversations();
//                    return;
//                }
//                case GuiAction.Close c -> {
//
//                }
//                case GuiAction.Disconnect d-> {
//                    System.out.println("=> Core received Disconnect. (stop networking / cleanup here)");
//                    if (incomingTimer != null) {
//                        incomingTimer.stop();
//                        incomingTimer = null;
//                    }
//                    System.out.println("=> Core received Disconnect. (stop networking / cleanup here)");
//                    if(discoverer != null && discoverer.isConnected()){
//                        discoverer.disconnect();
//                        messenger.close();
//                    }
//                }
//                case GuiAction.SendText t ->{
//                    // creation of the message
//
//                    // sending of the message
//                    boolean succeed = messenger.sendMessage(UUID.fromString(t.conversationId()), t.text());
//
//
//                }
//                case GuiAction.SendImage i -> {
//                    //creation of the image
//                    String msgId = "img-" + System.nanoTime();
//
//                    gui.apply(new GuiUpdate.MessageAppended(
//                            i.conversationId(),
//                            imageMsg(msgId, i.conversationId(), true, i.fileRef(), false, null)
//                    ));
//
//                    // sending of the message
//                    boolean succeed = messenger.sendImage(UUID.fromString(i.conversationId()), null);
//
//                    // display the success or the fail
//                    if(succeed){
//                        gui.apply(new GuiUpdate.MessageDeliveryUpdated(
//                                i.conversationId(),
//                                msgId,
//                                true,
//                                null
//                        ));
//                    }else{
//                        gui.apply(new GuiUpdate.MessageDeliveryUpdated(
//                                i.conversationId(),
//                                msgId,
//                                false,
//                                "Network Error"
//                        ));
//                    }
//
//                    //maj de la conv
//                    gui.apply(new GuiUpdate.ConversationUpserted(
//                            new ConversationSummaryUI(i.conversationId(), db.getPseudoFromUUID(UUID.fromString(i.conversationId())),
//                                    "[image]", Instant.now(), 0)
//                    ));
//                }
//                case GuiAction.SetReaction r -> {
//                    String key = r.conversationId() + "::" + r.messageId();
//
//                    // Map<String, String> myReactions = new HashMap<>();
//                    String prev = myReactions.get(key);
//                    Reaction reaction = Reaction.from(r.emojiOrNull());
//                    String payload = (reaction == Reaction.NONE) ? Reaction.NONE.name() : reaction.getEmoji();
//
//                    boolean succeed = messenger.reactToMsg(
//                            UUID.fromString(r.conversationId()),
//                            UUID.fromString(r.messageId()),
//                            payload
//                    );
//                    if(succeed){
//                        if (reaction == Reaction.NONE) {
//                            myReactions.remove(key);
//                        } else {
//                            myReactions.put(key, reaction.getEmoji());
//                        }
//
//                        // Rebuild counts (only "me" in this test)
//                        Map<String, Integer> counts = new LinkedHashMap<>();
//                        String now = myReactions.get(key);
//                        if (now != null) counts.put(now, 1);
//
//                        List<ReactionUI> list = counts.entrySet().stream()
//                                .map(e -> new ReactionUI(e.getKey(), e.getValue()))
//                                .toList();
//                        gui.apply(new GuiUpdate.MessageReactionsUpdated(
//                                r.conversationId(),
//                                r.messageId(),
//                                list,
//                                now
//                        ));
//                    }
//                }
//                case GuiAction.SelectConversation c-> {
//                    gui.apply(new GuiUpdate.ConversationSelected(c.conversationId()));
//                    loadConversationMessagesFrom(UUID.fromString(c.conversationId()));
//                    selectedChatroom = db.openChatroom(UUID.fromString(c.conversationId()));
//                }
//            }
//        });
//        gui.start();
//        try {
//            GuiApp.runCli(discoverer, messenger, ContactList.getInstance());
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    private static void runCli(NetworkDiscoverer discoverer, Messenger messenger, ContactList contactList) throws Exception {
//        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
//
//        while (true) {
//            System.out.print("> ");
//            String line = in.readLine();
//            if (line == null) return;
//
//            line = line.trim();
//            if (line.isEmpty()) continue;
//
//            if (line.equals("/help")) {
//                System.out.println("""
//                        Commands:
//                          /who                     list connected users (pseudo + uuid)
//                          /send <uuid> <text...>    send a text message
//                          /pseudo <newPseudo>       request pseudo change
//                          /state                    print discovery state
//                          /quit                     exit
//                        """);
//                continue;
//            }
//
//            if (line.equals("/who")) {
//                contactList.print();
//                continue;
//            }
//
//            if (line.equals("/state")) {
//                System.out.println("Discovery state: " + discoverer.getState());
//                continue;
//            }
//
//            if (line.equals("/quit")) {
//                discoverer.disconnect();
//                return;
//            }
//
//            if (line.startsWith("/pseudo ")) {
//                String newPseudo = line.substring("/pseudo ".length()).trim();
//                if (newPseudo.isEmpty()) {
//                    System.out.println("Usage: /pseudo <newPseudo>");
//                    continue;
//                }
//                boolean ok = discoverer.changePseudo(newPseudo);
//                System.out.println(ok ? "Pseudo accepted: " + newPseudo : "Pseudo rejected.");
//                continue;
//            }
//
//            if (line.startsWith("/send ")) {
//                String rest = line.substring("/send ".length()).trim();
//                int space = rest.indexOf(' ');
//                if (space <= 0) {
//                    System.out.println("Usage: /send <uuid> <text...>");
//                    continue;
//                }
//
//                String uuidStr = rest.substring(0, space).trim();
//                String text = rest.substring(space + 1).trim();
//                if (text.isEmpty()) {
//                    System.out.println("Message is empty.");
//                    continue;
//                }
//
//                UUID target;
//                try {
//                    target = UUID.fromString(uuidStr);
//                } catch (IllegalArgumentException e) {
//                    System.out.println("Invalid UUID: " + uuidStr);
//                    continue;
//                }
//
//                boolean ok = messenger.sendMessage(target, text);
//                System.out.println(ok ? "Sent." : "Failed (unknown peer in ContactList or TCP error).");
//                continue;
//            }
//
//            System.out.println("Unknown command. Type /help");
//        }
//    }
//
//    private Optional<InetAddress> findLocalIpv4() {
//        try {
//            Enumeration<NetworkInterface> ifaces = NetworkInterface.getNetworkInterfaces();
//            if (ifaces == null) return Optional.empty();
//
//            List<InetAddress> candidates = new ArrayList<>();
//
//            while (ifaces.hasMoreElements()) {
//                NetworkInterface ni = ifaces.nextElement();
//
//                // Filter out interfaces that should not be used for peer discovery.
//                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) continue;
//
//                // Gather IPv4 addresses.
//                for (InetAddress addr : Collections.list(ni.getInetAddresses())) {
//                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
//                        candidates.add(addr);
//                    }
//                }
//            }
//
//            // Prefer private LAN addresses first (more likely to be reachable by peers).
//            return candidates.stream()
//                    .filter(InetAddress::isSiteLocalAddress)
//                    .findFirst()
//                    .or(() -> candidates.stream().findFirst());
//
//        } catch (SocketException e) {
//            LOG.error("Failed to enumerate network interfaces", e);
//            return Optional.empty();
//        }
//
//    }
//
//    private static MessageUI textMsg(
//            String msgId,
//            String convId,
//            boolean isMine,
//            String text,
//            boolean delivered,
//            String failReason
//    ) {
//        return new MessageUI(
//                msgId,
//                convId,
//                isMine,
//                Instant.now(),
//                MessageType.TEXT,
//                text,
//                null,
//                delivered,
//                failReason,
//                List.of(),
//                null
//        );
//    }
//
//    private static MessageUI imageMsg(
//            String msgId,
//            String convId,
//            boolean isMine,
//            String fileRef,
//            boolean delivered,
//            String failReason
//    ) {
//        return new MessageUI(
//                msgId,
//                convId,
//                isMine,
//                Instant.now(),
//                MessageType.IMAGE,
//                null,
//                fileRef,
//                delivered,
//                failReason,
//                List.of(),
//                null
//        );
//    }
//
//    @Override
//    public void onTextMessageReceived(TextMsg msg) {
//        gui.apply(
//                new GuiUpdate.MessageAppended(
//                        msg.getOwner().toString(),
//                        textMsg(
//                                msg.getMsgId().toString(),
//                                msg.getOwner().toString(),
//                                false,
//                                msg.getContent(),
//                                true,
//                                null
//                        )
//                )
//        );
//        //db.sendReceivedMessage(msg.getOwner(), msg.getContent());
//    }
//
//    @Override
//    public void onTextMessageSent(TextMsg msg) {
//        gui.apply(new GuiUpdate.MessageAppended(
//                msg.getTargetID().toString(),
//                textMsg(msg.getMsgId().toString(),msg.getTargetID().toString(), true, msg.getContent(), false, null)
//        ));
//
//        boolean succeed = true;
//        // display the success or the fail
//        if(succeed){
//            gui.apply(new GuiUpdate.MessageDeliveryUpdated(
//                    msg.getTargetID().toString(),
//                    msg.getMsgId().toString(),
//                    true,
//                    null
//            ));
//        }else{
//            gui.apply(new GuiUpdate.MessageDeliveryUpdated(
//                    msg.getTargetID().toString(),
//                    msg.getMsgId().toString(),
//                    false,
//                    "Network Error"
//            ));
//        }
//
//        // maj de la conv.
//        gui.apply(new GuiUpdate.ConversationUpserted(
//                new ConversationSummaryUI(msg.getTargetID().toString(), db.getPseudoFromUUID(msg.getMsgId()),
//                        "[image]", Instant.now(), 0)
//        ));
//    }
//
//    @Override
//    public void onReactionReceived(ReactionMsg msg) {
//        String key = msg.getOwner().toString()+"::" +msg.getMsgId().toString();
//
//        // Map<String, String> myReactions = new HashMap<>();
//        String prev = myReactions.get(key);
//
//        Reaction reaction = Reaction.from(msg.getReaction());
//        if (reaction == Reaction.NONE) {
//            myReactions.remove(key);
//        } else {
//            myReactions.put(key, reaction.getEmoji());
//        }
//
//        // Rebuild counts (only "me" in this test)
//        Map<String, Integer> counts = new LinkedHashMap<>();
//        String now = myReactions.get(key);
//        if (now != null) counts.put(now, 1);
//
//        List<ReactionUI> list = counts.entrySet().stream()
//                .map(e -> new ReactionUI(e.getKey(), e.getValue()))
//                .toList();
//        gui.apply(new GuiUpdate.MessageReactionsUpdated(
//                msg.getOwner().toString(),
//                msg.getTargetMsgId().toString(),
//                list,
//                now
//        ));
//    }
//
//    @Override
//    public void onReactionSent(ReactionMsg msg) {
//
//    }
//
//    @Override
//    public void onImageReceived(ImageMsg msg) {
//
//    }
//
//    @Override
//    public void onImageSent(ImageMsg msg) {
//
//    }
//
//    @Override
//    public void onUserAdded(User user) {
//        gui.apply(new GuiUpdate.ConversationUpserted(
//                new ConversationSummaryUI(
//                        user.getID().toString(),
//                        user.getPseudo(),
//                        "PAS IMPLEMENTER",
//                        Instant.now(),
//                        0
//                )
//        ));
//    }
//
//    @Override
//    public void onUserRemoved(User user) {
//
//    }
//
//    @Override
//    public void onPseudoChange(User user, String oldPseudo,  String newPseudo) {
//
//    }
//}
