
package fr.insa.chatsystem.controllers;

import fr.insa.chatsystem.db.ContactRepository;
import fr.insa.chatsystem.db.MessageRepository;
import fr.insa.chatsystem.models.Chatroom;
import fr.insa.chatsystem.models.Contact;
import fr.insa.chatsystem.models.Direction;
import fr.insa.chatsystem.net.discovery.models.ContactList;
import fr.insa.chatsystem.net.discovery.models.User;
import fr.insa.chatsystem.net.messaging.MessagingListener;
import fr.insa.chatsystem.net.messaging.Messenger;
import fr.insa.chatsystem.net.messaging.models.ImageMsg;
import fr.insa.chatsystem.net.messaging.models.ReactionMsg;
import fr.insa.chatsystem.net.messaging.models.TextMsg;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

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
    private final Map<String, Chatroom> chatrooms = new HashMap<>();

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
            Integer.parseInt(contact.getUserId()),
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
        String senderUserId = String.valueOf(msg.getOwner());

        Contact contact = contactRepository
            .findByUserId(senderUserId)
            .orElseGet(() -> {
                User user = ContactList.getInstance().getUserFromID(msg.getOwner());
                String username = (user != null) ? user.getPseudo() : "user-" + senderUserId;
                Contact newContact = new Contact(senderUserId, username);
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
        // Reactions persistence/logic can be added when supported by the domain
    }

    @Override
    public void onImageReceived(ImageMsg msg) {
        // Image handling is out of scope for text chat history
    }
}
