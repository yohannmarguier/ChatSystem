//package fr.insa.chatsystem.tempapps;
//
//import fr.insa.chatsystem.gui.api.*;
//import fr.insa.chatsystem.gui.app.GuiBootstrap;
//import fr.insa.chatsystem.gui.impl.SwingGuiFacade;
//import fr.insa.chatsystem.db.models.Reaction;
//
//import java.time.Instant;
//import java.util.*;
//
//public final class GuiTestApp {
//
//    private static final Random RNG = new Random();
//    private static final Map<String, String> myReactions = new HashMap<>();
//    private static javax.swing.Timer incomingTimer;
//    private static int incomingSeq = 0;
//
//    public static void run(String[] args) throws Exception {
//        //UIManager.put("PopupMenu.border", BorderFactory.createEmptyBorder());
//        //UIManager.put("PopupMenu.borderPainted", Boolean.FALSE);
//        GuiBootstrap bootstrap = new GuiBootstrap();
//        GuiFacade gui = new SwingGuiFacade(bootstrap, );
//
//        gui.setActionHandler(action -> {
//            System.out.println("[GUI ACTION] " + action);
//
//            /// ---- CONNECT ----
//            if (action instanceof GuiAction.Connect c) {
//                if (c.requestedPseudo().isBlank()) {
//                    gui.apply(new GuiUpdate.ConnectionStateChanged(ConnectionState.ERROR, "Pseudo required"));
//                    return;
//                }
//
//                gui.apply(new GuiUpdate.ConnectionStateChanged(ConnectionState.CONNECTED, null));
//                gui.apply(new GuiUpdate.ShowScreen(Screen.MESSENGER));
//
//                seedConversations(gui);
//
//                // Select first conversation by default
//                gui.apply(new GuiUpdate.ConversationSelected("c1"));
//
//                // Seed a few messages
//                gui.apply(new GuiUpdate.MessageAppended("c1", textMsg("m1", "c1", false, "Hey 👋", true, null)));
//                gui.apply(new GuiUpdate.MessageAppended("c2", textMsg("m2", "c1", true, "Yo!", true, null)));
//                gui.apply(new GuiUpdate.MessageAppended("c3", textMsg("m3", "c2", false, "Ping", true, null)));
//
//                // ---- Simulate incoming messages every second (for unread test) ----
//                if (incomingTimer != null) incomingTimer.stop();
//
//                incomingTimer = new javax.swing.Timer(1, e -> {
//                    incomingSeq++;
//
//                    // alternate conversations (c2, c3) to see unread + sorting
//                    String cid = "c1";
//                    String mid = "auto-" + incomingSeq;
//
//                    gui.apply(new GuiUpdate.MessageAppended(
//                            cid,
//                            textMsg(mid, cid, false, "Auto msg #" + incomingSeq, true, null)
//                    ));
//
//                    // optional: if you still do ConversationUpserted manually in App for preview/time,
//                    // you can keep it, but with the new AppState bumpConversationFromMessage(), it's not required.
//                });
//                incomingTimer.setRepeats(true);
//                incomingTimer.start();
//                return;
//            }
//
//            // ---- DISCONNECT (window closed) ----
//            if (action instanceof GuiAction.Disconnect) {
//                System.out.println("=> Core received Disconnect. (stop networking / cleanup here)");
//                if (incomingTimer != null) {
//                    incomingTimer.stop();
//                    incomingTimer = null;
//                }
//                System.out.println("=> Core received Disconnect. (stop networking / cleanup here)");
//                return;
//            }
//
//            // ---- SELECT CONVERSATION ----
//            if (action instanceof GuiAction.SelectConversation sc) {
//                gui.apply(new GuiUpdate.ConversationSelected(sc.conversationId()));
//                return;
//            }
//
//            // ---- SEND TEXT ----
//            if (action instanceof GuiAction.SendText st) {
//                String msgId = "local-" + System.nanoTime();
//
//                // append locally (delivered=false for now)
//                gui.apply(new GuiUpdate.MessageAppended(
//                        st.conversationId(),
//                        textMsg(msgId, st.conversationId(), true, st.text(), false, null)
//                ));
//
//                // simulate success/failure
//                boolean ok = RNG.nextInt(10) >= 2; // 80% success
//                if (false) {
//                    gui.apply(new GuiUpdate.MessageDeliveryUpdated(st.conversationId(), msgId, true, null));
//                } else {
//                    System.out.println("Erreur sending");
//                    gui.apply(new GuiUpdate.MessageDeliveryUpdated(st.conversationId(), msgId, false, "Network error (simulated)"));
//                    gui.apply(new GuiUpdate.Toast(ToastLevel.ERROR, "Message failed to send (simulated)"));
//                    gui.apply(new GuiUpdate.MessageReactionsUpdated(st.conversationId(), msgId, List.of(new ReactionUI("❤️", 2), new ReactionUI("😂", 1)),
//                            null));
//                }
//
//                // also update conversation preview (optional)
//                gui.apply(new GuiUpdate.ConversationUpserted(
//                        new ConversationSummaryUI(st.conversationId(), titleOf(st.conversationId()),
//                                st.text(), Instant.now(), 0)
//                ));
//                return;
//            }
//
//            // ---- SEND IMAGE ----
//            if (action instanceof GuiAction.SendImage si) {
//                String msgId = "img-" + System.nanoTime();
//
//                gui.apply(new GuiUpdate.MessageAppended(
//                        si.conversationId(),
//                        imageMsg(msgId, si.conversationId(), true, si.fileRef(), false, null)
//                ));
//
//                // simulate success
//                gui.apply(new GuiUpdate.MessageDeliveryUpdated(si.conversationId(), msgId, true, null));
//
//                gui.apply(new GuiUpdate.ConversationUpserted(
//                        new ConversationSummaryUI(si.conversationId(), titleOf(si.conversationId()),
//                                "[image]", Instant.now(), 0)
//                ));
//            }
//
//            if (action instanceof GuiAction.SetReaction r) {
//                // Ici on simule "1 réaction par user" (toi)
//                // Tu peux garder une map (convId+msgId -> myEmoji)
//                // et recalculer les counts.
//
//                String key = r.conversationId() + "::" + r.messageId();
//
//                // Map<String, String> myReactions = new HashMap<>();
//                String prev = myReactions.get(key);
//
//                Reaction reaction = Reaction.from(r.emojiOrNull());
//                if (reaction == Reaction.NONE) {
//                    myReactions.remove(key);
//                } else {
//                    myReactions.put(key, reaction.getEmoji());
//                }
//
//                // Rebuild counts (only "me" in this test)
//                Map<String, Integer> counts = new LinkedHashMap<>();
//                String now = myReactions.get(key);
//                if (now != null) counts.put(now, 1);
//
//                List<ReactionUI> list = counts.entrySet().stream()
//                        .map(e -> new ReactionUI(e.getKey(), e.getValue()))
//                        .toList();
//
//                gui.apply(new GuiUpdate.MessageReactionsUpdated(
//                        r.conversationId(),
//                        r.messageId(),
//                        list,
//                        now
//                ));
//            }
//        });
//
//        gui.start();
//    }
//
//    private static void seedConversations(GuiFacade gui) {
//        gui.apply(new GuiUpdate.ConversationUpserted(
//                new ConversationSummaryUI("c1", "Alice", "Hey 👋", Instant.now(), 0)
//        ));
//        gui.apply(new GuiUpdate.ConversationUpserted(
//                new ConversationSummaryUI("c2", "Bob", "Ping", Instant.now(), 2)
//        ));
//        gui.apply(new GuiUpdate.ConversationUpserted(
//                new ConversationSummaryUI("c3", "Charlie", "Yo", Instant.now(), 0)
//        ));
//    }
//
//    private static String titleOf(String conversationId) {
//        return switch (conversationId) {
//            case "c1" -> "Alice";
//            case "c2" -> "Bob";
//            case "c3" -> "Charlie";
//            default -> "Unknown";
//        };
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
//}
