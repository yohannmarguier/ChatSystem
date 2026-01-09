package fr.insa.chatsystem.db.models;

import fr.insa.chatsystem.db.MessageRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Logical chatroom representing a 1-to-1 conversation with a single contact.
 * This class is NOT persisted directly in the database.
 */
public class Chatroom {

    private final Contact contact;
    private final MessageRepository messageRepository;
    private final List<Message> messages;

    public Chatroom(Contact contact, MessageRepository messageRepository) {
        this.contact = contact;
        this.messageRepository = messageRepository;
        this.messages = new ArrayList<>();
    }

    /**
     * Load message history from the database.
     * Should be called when opening the chatroom.
     */
    public void loadHistory() {
        messages.clear();
        messages.addAll(messageRepository.findMessagesByContact(contact));
    }

    /**
     * Add a sent message (local user).
     */
    public void addSentMessage(String content) {
        addSentMessage(content, LocalDateTime.now());
    }

    /**
     * Add a sent message using the provided timestamp.
     */
    public void addSentMessage(String content, LocalDateTime timestamp) {
        addMessage(content, Direction.SENT, timestamp);
    }

    /**
     * Add a received message (remote contact).
     */
    public void addReceivedMessage(String content) {
        addReceivedMessage(content, LocalDateTime.now());
    }

    /**
     * Add a received message using the provided timestamp.
     */
    public void addReceivedMessage(String content, LocalDateTime timestamp) {
        addMessage(content, Direction.RECEIVED, timestamp);
    }

    private void addMessage(String content, Direction direction, LocalDateTime timestamp) {
        messages.add(new Message(content, timestamp, direction));
    }

    public void reactToMessage(long messageId, Reaction reaction) {
        Objects.requireNonNull(reaction, "reaction");

        Message message = findMessageById(messageId);
        if (message == null) {
            throw new IllegalArgumentException("Message not found: " + messageId);
        }

        messageRepository.updateReaction(messageId, reaction);
        message.setReaction(reaction);
    }

    private Message findMessageById(long messageId) {
        for (Message message : messages) {
            if (message.getId() == messageId) {
                return message;
            }
        }
        return null;
    }

    public Contact getContact() {
        return contact;
    }

    /**
     * Returns the messages to be displayed by the GUI.
     */
    public List<Message> getMessages() {
        return List.copyOf(messages);
    }
}
