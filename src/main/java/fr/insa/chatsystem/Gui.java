package fr.insa.chatsystem;

import fr.insa.chatsystem.db.MessageRepository;
import fr.insa.chatsystem.db.models.*;
import fr.insa.chatsystem.gui.api.*;
import fr.insa.chatsystem.gui.app.GuiBootstrap;
import fr.insa.chatsystem.gui.impl.SwingGuiFacade;
import fr.insa.chatsystem.net.discovery.core.NetworkDiscoverer;
import fr.insa.chatsystem.net.discovery.models.ContactList;
import fr.insa.chatsystem.net.discovery.models.User;

import java.net.InetAddress;
import java.time.Instant;
import java.util.*;

public class Gui implements ContactList.Listener{

    private final AppContext appContext;
    private final GuiBootstrap bootstrap;
    private final SwingGuiFacade gui;

    private final Map<String, String> myReactions = new HashMap<>();

    private Chatroom selectedChatroom;

    private GuiNetworkEventHandler networkEventHandler;
    private GuiMessagingEventHandler messagingEventHandler;

    public Gui(AppContext appContext) {
        this.appContext = appContext;
        this.bootstrap = new GuiBootstrap();
        this.gui = new SwingGuiFacade(bootstrap);

        appContext.networker().subscribe(networkEventHandler =  new GuiNetworkEventHandler(appContext));
        appContext.messenger().subscribe(messagingEventHandler = new GuiMessagingEventHandler(appContext, gui));

        this.selectedChatroom = null;
        appContext.contactList().subscribe(this);
    }

    public void run() {
        setActionHandler();
        gui.start();
    }

    private void handleHostUserConnection(GuiAction.Connect c) {
        if (c.requestedPseudo().isBlank()) {
            gui.apply(new GuiUpdate.ConnectionStateChanged(ConnectionState.ERROR, "Pseudo required"));
            return;
        }

        boolean isConnected = appContext.networker().connectAs(c.requestedPseudo());
        if(!isConnected){
            gui.apply(new GuiUpdate.ConnectionStateChanged(ConnectionState.ERROR, "Pseudo is already used"));
            return;
        }

        appContext.contactList().getHostUser().setPseudo(c.requestedPseudo());
        gui.apply(new GuiUpdate.ConnectionStateChanged(ConnectionState.CONNECTED, "Connection succeed with "+ c.requestedPseudo()));

        List<User> users = ContactList.getInstance().getConnectedUsers();
        List<Contact> contacts = new ArrayList<>();
        for(User u : users){
            contacts.add(new Contact(u.getID(), u.getPseudo()));
        }
        appContext.db().updateDB(contacts);
        loadAllConversations();
        return;
    }

    private void handleHostUserDisconnection(GuiAction.Disconnect c) {
        System.out.println("=> Core received Disconnect. (stop networking / cleanup here)");

        if(appContext.networker() != null && appContext.networker().isConnected()){
            appContext.networker().disconnect();
        }

        // Reset UI to login
        gui.apply(new GuiUpdate.ConnectionStateChanged(ConnectionState.DISCONNECTED, null));
        gui.apply(new GuiUpdate.ShowScreen(Screen.LOGIN));
    }

    public void setActionHandler() {
        gui.setActionHandler(action -> {
            switch(action){
                case GuiAction.Connect c -> {
                    handleHostUserConnection(c);
                }
                case GuiAction.Disconnect d-> {
                    handleHostUserDisconnection(d);
                }
                case GuiAction.SendText t ->{
                    appContext.messenger().sendMessage(UUID.fromString(t.conversationId()), t.text());
                }
                case GuiAction.SendImage i -> {
                    appContext.messenger().sendImage(UUID.fromString(i.conversationId()), null);
                }
                case GuiAction.SetReaction r -> {
                    String key = r.conversationId() + "::" + r.messageId();

                    // Map<String, String> myReactions = new HashMap<>();
                    String prev = myReactions.get(key);
                    Reaction reaction = Reaction.from(r.emojiOrNull());
                    String payload = (reaction == Reaction.NONE) ? Reaction.NONE.name() : reaction.getEmoji();

                    boolean succeed = appContext.messenger().reactToMsg(
                            UUID.fromString(r.conversationId()),
                            UUID.fromString(r.messageId()),
                            payload
                    );
                    if(succeed){
                        if (reaction == Reaction.NONE) {
                            myReactions.remove(key);
                        } else {
                            myReactions.put(key, reaction.getEmoji());
                        }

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
                    selectedChatroom = appContext.db().openChatroom(UUID.fromString(c.conversationId()));
                }
            }
        });
    }

    /*-------------------------------------------------------UTILS----------------------------------------------------*/

    private void loadAllConversations(){
        List<Contact> contacts = appContext.db().getAllContacts();

        for(Contact c : contacts){
            Chatroom chatroom = appContext.db().openChatroom(c.getUserId());
            chatroom.loadHistory();
            gui.apply(new GuiUpdate.ConversationUpserted(
                    new ConversationSummaryUI(
                            c.getUserId().toString(),
                            c.getUsername(),
                            "",
                            Instant.now(),
                            0
                    )
            ));

            Message lastMessage = null;

            /**
             * Load Messages
             */
            for(Message msg : chatroom.getMessages()){

                if(lastMessage == null){
                    lastMessage = msg;
                }else if(lastMessage.getTimestamp().isBefore(msg.getTimestamp())){
                    lastMessage = msg;
                }


                ArrayList<ReactionUI> reacts = new ArrayList<>();
                String myReactionEmojiOrNull = null;
                if (msg.getReaction() != Reaction.NONE) {
                    reacts.add(new ReactionUI(msg.getReaction().getEmoji(), 1));
                    myReactionEmojiOrNull = msg.getReaction().getEmoji();
                }
                gui.apply(new GuiUpdate.MessageAppended(
                        c.getUserId().toString(),
                        new MessageUI(
                                String.valueOf(msg.getId()),
                                c.getUserId().toString(),
                                msg.getDirection().equals(Direction.SENT),
                                Instant.now(),
                                MessageType.TEXT,
                                msg.getContent(),
                                null,
                                true,
                                null,
                                reacts,
                                myReactionEmojiOrNull
                        )
                ));
            }

            /**
             * displays the last message
             */
            if(lastMessage != null){
                gui.apply(new GuiUpdate.ConversationUpserted(
                        new ConversationSummaryUI(
                                c.getUserId().toString(),
                                c.getUsername(),
                                lastMessage.getContent(),
                                Instant.now(),
                                0
                        )
                ));
            }
        }
    }

    /**
     * @param user
     */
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

    /**
     *
     */
    @Override
    public void onUserRemoved() {

    }

    /**
     *
     */
    @Override
    public void onPseudoChange() {

    }
}
