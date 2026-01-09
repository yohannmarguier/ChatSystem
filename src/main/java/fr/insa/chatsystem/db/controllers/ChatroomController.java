
package fr.insa.chatsystem.db.controllers;

import fr.insa.chatsystem.db.ContactRepository;
import fr.insa.chatsystem.db.MessageRepository;
import fr.insa.chatsystem.db.models.Chatroom;
import fr.insa.chatsystem.db.models.Contact;
import fr.insa.chatsystem.db.models.Direction;
import fr.insa.chatsystem.db.models.Reaction;
import fr.insa.chatsystem.net.discovery.models.ContactList;
import fr.insa.chatsystem.net.discovery.models.User;
import fr.insa.chatsystem.net.messaging.Messenger;
import fr.insa.chatsystem.net.messaging.events.MessagingListener;
import fr.insa.chatsystem.net.messaging.models.ImageMsg;
import fr.insa.chatsystem.net.messaging.models.ReactionMsg;
import fr.insa.chatsystem.net.messaging.models.TextMsg;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Orchestrates chatrooms and bridges Messaging events with persistence.
 */
public class ChatroomController implements MessagingListener {

    private final Messenger messenger;
    private final ContactRepository contactRepository;
    private final MessageRepository messageRepository;

    /**
     * One chatroom per contact (1-to-1 chat).
     */
    private final Map<UUID, Chatroom> chatrooms = new HashMap<>();

    public ChatroomController(
            Messenger messenger,
            ContactRepository contactRepository,
            MessageRepository messageRepository
    ) {
        this.messenger = messenger;
        this.contactRepository = contactRepository;
        this.messageRepository = messageRepository;

        // Subscribe to incoming messaging events
        this.messenger.subscribe(this);
    }

    /**
     * Open (or retrieve) a chatroom for a given contact.
     */
    public Chatroom openChat(Contact contact) {
        contactRepository.upsertContact(contact);

        return chatrooms.computeIfAbsent(
            contact.getUserId(),
            id -> {
                Chatroom chatroom = new Chatroom(contact, messageRepository);
                chatroom.loadHistory();
                return chatroom;
            }
        );
    }

    /**
     * Send a message to a contact.
     */
    public void sendMessage(Contact contact, String content) {
        Chatroom chatroom = openChat(contact);

        // Network send
        messenger.sendMessage(
            contact.getUserId(),
            content
        );

        LocalDateTime timestamp = LocalDateTime.now();

        // Local persistence + memory update
        messageRepository.saveMessage(contact, content, Direction.SENT, timestamp);
        chatroom.addSentMessage(content, timestamp);
    }

    /**
     * Incoming text message from the Messaging layer.
     */
    @Override
    public void onTextMessageReceived(TextMsg msg) {

        UUID owner = msg.getOwner();
        Contact contact = contactRepository
            .findByUserId(owner)
            .orElseGet(() -> {
                User user = ContactList.getInstance().getUserFromUUID(msg.getOwner());
                String username = (user != null) ? user.getPseudo() : "user-" + owner.toString();
                Contact newContact = new Contact(owner, username);
                contactRepository.upsertContact(newContact);
                return newContact;
            });

        Chatroom chatroom = openChat(contact);
        LocalDateTime timestamp = LocalDateTime.now();

        messageRepository.saveMessage(contact, msg.getContent(), Direction.RECEIVED, timestamp);
        chatroom.addReceivedMessage(msg.getContent(), timestamp);

        // GUI notification can be triggered here if needed
    }

    /**
     * Compatibility hook if another component still calls the legacy callback name.
     */
    public void onTextMsg(TextMsg msg) {
        onTextMessageReceived(msg);
    }

    @Override
    public void onReaction(ReactionMsg msg) {
        // Reactions are handled via onReactionReceived to avoid duplicate processing.
    }

    @Override
    public void onReactionReceived(UUID senderId, long messageId, Reaction reaction) {
        Contact contact = contactRepository
            .findByUserId(senderId)
            .orElseGet(() -> {
                User user = ContactList.getInstance().getUserFromUUID(senderId);
                String username = (user != null) ? user.getPseudo() : "user-" + senderId;
                Contact newContact = new Contact(senderId, username);
                contactRepository.upsertContact(newContact);
                return newContact;
            });

        Chatroom chatroom = openChat(contact);
        chatroom.loadHistory();
        try {
            chatroom.reactToMessage(messageId, reaction);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public void onImageReceived(ImageMsg msg) {
        // Image handling is out of scope for text chat history
    }

    private static Reaction parseReaction(String raw) {
        if (raw == null || raw.isBlank()) {
            return Reaction.NONE;
        }

        String normalized = raw.trim().toUpperCase(java.util.Locale.ROOT);
        try {
            return Reaction.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            for (Reaction reaction : Reaction.values()) {
                if (reaction.getEmoji().equals(raw)) {
                    return reaction;
                }
            }
            return Reaction.NONE;
        }
    }
}
