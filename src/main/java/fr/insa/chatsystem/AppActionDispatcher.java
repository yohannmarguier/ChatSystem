package fr.insa.chatsystem;

import fr.insa.chatsystem.db.models.*;
import fr.insa.chatsystem.gui.api.*;
import fr.insa.chatsystem.net.discovery.models.ContactList;
import fr.insa.chatsystem.net.discovery.models.User;

import java.time.Instant;
import java.util.*;

public class AppActionDispatcher {

    private AppContext appContext;
    private final GuiFacade gui;

    public AppActionDispatcher(AppContext appContext, GuiFacade gui) {
        this.appContext = appContext;
        this.gui = gui;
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

    private void handleClosure(GuiAction.Close c){
        App.safeClose(appContext.networker(), appContext.messenger(), appContext.db());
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
                case GuiAction.Close c -> {
                    handleClosure(c);
                }
                case GuiAction.SendText t ->{// selon ton archi
                    if (appContext.contactList().getUserFromUUID(UUID.fromString(t.conversationId())) == null) {
                        gui.apply(new GuiUpdate.Toast(ToastLevel.ERROR, "USER "+t.conversationId()+" is offline"));
                        return;
                    }
                    appContext.messenger().sendMessage(UUID.fromString(t.conversationId()), t.text());
                }
                case GuiAction.SendImage i -> {
                    if (appContext.contactList().getUserFromUUID(UUID.fromString(i.conversationId())) == null) {
                        gui.apply(new GuiUpdate.Toast(ToastLevel.ERROR, "USER "+i.conversationId()+" is offline"));
                        return;
                    }
                    appContext.messenger().sendImage(UUID.fromString(i.conversationId()), null);
                }
                case GuiAction.SetReaction r -> {
                    if (appContext.contactList().getUserFromUUID(UUID.fromString(r.conversationId())) == null) {
                        gui.apply(new GuiUpdate.Toast(ToastLevel.ERROR, "USER "+r.conversationId()+" is offline"));
                        return;
                    }

                    String key = r.conversationId() + "::" + r.messageId();

                    // Map<String, String> myReactions = new HashMap<>();
                    String prev = appContext.myReactions().get(key);
                    Reaction reaction = Reaction.from(r.emojiOrNull());
                    String payload = (reaction == Reaction.NONE) ? Reaction.NONE.name() : reaction.getEmoji();

                    boolean succeed = appContext.messenger().reactToMsg(
                            UUID.fromString(r.conversationId()),
                            UUID.fromString(r.messageId()),
                            payload
                    );
                    if(succeed){
                        if (reaction == Reaction.NONE) {
                            appContext.myReactions().remove(key);
                        } else {
                            appContext.myReactions().put(key, reaction.getEmoji());
                        }

                        // Rebuild counts (only "me" in this test)
                        Map<String, Integer> counts = new LinkedHashMap<>();
                        String now = appContext.myReactions().get(key);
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
                    appContext.setSelectedChatroom(appContext.db().openChatroom(UUID.fromString(c.conversationId())));
                }
                case GuiAction.ChangePseudo cp -> {
                    String pseudo = cp.newPseudo().trim();
                    if (pseudo.isEmpty()) {
                        gui.apply(new GuiUpdate.PseudoChangeFailed("Pseudo required"));
                        return;
                    }

                    //boolean ok = backend.tryChangePseudo(pseudo); // <-- ta fonction bool
                    boolean ok = appContext.networker().changePseudo(pseudo);
                    if (!ok) {
                        gui.apply(new GuiUpdate.PseudoChangeFailed("Pseudo is already used"));
                        return;
                    }

                    gui.apply(new GuiUpdate.PseudoChanged(pseudo));
                    gui.apply(new GuiUpdate.ConversationUpserted(
                            new ConversationSummaryUI(
                                    cp.conversationId(),
                                    pseudo,
                                    "",
                                    Instant.now(),
                                    0
                            )
                    ));

                    gui.apply(
                            new GuiUpdate.ConversationPresenceUpdated(
                                    cp.conversationId(),
                                    true
                            )
                    );
                    // optionnel : toast
                    // gui.apply(new GuiUpdate.Toast(ToastLevel.INFO, "Pseudo updated"));
                    return;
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

}
