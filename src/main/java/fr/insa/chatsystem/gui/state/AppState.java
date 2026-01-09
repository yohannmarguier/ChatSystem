package fr.insa.chatsystem.gui.state;

import fr.insa.chatsystem.gui.api.ConversationSummaryUI;
import fr.insa.chatsystem.gui.api.MessageUI;
import fr.insa.chatsystem.gui.api.ReactionUI;

import java.util.*;
import java.util.List;

public final class AppState {

    private String selectedConversationId;
    private final Map<String, ConversationSummaryUI> conversations = new LinkedHashMap<>();
    private final Map<String, List<MessageUI>> messagesByConversation = new HashMap<>();

    public String selectedConversationId() {
        return selectedConversationId;
    }

    public void selectConversation(String conversationId) {
        this.selectedConversationId = conversationId;
    }

    public Collection<ConversationSummaryUI> conversations() {
        return conversations.values();
    }

    public List<MessageUI> messagesForSelectedConversation() {
        if (selectedConversationId == null) return List.of();
        return messagesByConversation.getOrDefault(selectedConversationId, List.of());
    }

    public void upsertConversation(ConversationSummaryUI c) {
        conversations.put(c.conversationId(), c);
    }

    public void appendMessage(String conversationId, MessageUI m) {
        messagesByConversation
                .computeIfAbsent(conversationId, k -> new ArrayList<>())
                .add(m);
    }

    /**
     * Updates delivery status of an existing message.
     *
     * @return true if a message was found and updated, false otherwise
     */
    public boolean updateDelivery(String conversationId, String messageId, boolean delivered, String reasonOrNull) {
        System.out.println("updateDelivery hit: " + messageId + " delivered=" + delivered + " reason=" + reasonOrNull);
        List<MessageUI> list = messagesByConversation.get(conversationId);
        if (list == null || list.isEmpty()) return false;

        for (int i = 0; i < list.size(); i++) {
            MessageUI cur = list.get(i);
            if (!cur.messageId().equals(messageId)) continue;

            // Create a new immutable MessageUI with updated fields
            MessageUI updated = new MessageUI(
                    cur.messageId(),
                    cur.conversationId(),
                    cur.isMine(),
                    cur.timestamp(),
                    cur.type(),
                    cur.textOrNull(),
                    cur.imageRefOrNull(),
                    delivered,
                    reasonOrNull,
                    cur.reactions(),
                    cur.myReactionEmojiOrNull()
            );

            list.set(i, updated);
            return true;
        }
        return false;
    }

    public boolean updateReactions(String conversationId, String messageId,
                                   List<ReactionUI> reactions, String myReactionEmojiOrNull) {
        List<MessageUI> list = messagesByConversation.get(conversationId);
        if (list == null || list.isEmpty()) return false;

        for (int i = 0; i < list.size(); i++) {
            MessageUI cur = list.get(i);
            if (!cur.messageId().equals(messageId)) continue;

            MessageUI updated = new MessageUI(
                    cur.messageId(),
                    cur.conversationId(),
                    cur.isMine(),
                    cur.timestamp(),
                    cur.type(),
                    cur.textOrNull(),
                    cur.imageRefOrNull(),
                    cur.delivered(),
                    cur.failedReasonOrNull(),
                    reactions,
                    myReactionEmojiOrNull
            );
            list.set(i, updated);
            return true;
        }
        return false;
    }
}
