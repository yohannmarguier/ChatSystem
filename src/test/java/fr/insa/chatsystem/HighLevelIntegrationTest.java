package fr.insa.chatsystem;

import fr.insa.chatsystem.db.ContactRepository;
import fr.insa.chatsystem.db.MessageRepository;
import fr.insa.chatsystem.db.SQLiteDatabase;
import fr.insa.chatsystem.db.api.DBFacade;
import fr.insa.chatsystem.db.api.DBListener;
import fr.insa.chatsystem.db.controllers.ChatroomController;
import fr.insa.chatsystem.db.events.DBEventsManager;
import fr.insa.chatsystem.db.models.Chatroom;
import fr.insa.chatsystem.db.models.Contact;
import fr.insa.chatsystem.db.models.Direction;
import fr.insa.chatsystem.db.models.Message;
import fr.insa.chatsystem.db.models.Reaction;
import fr.insa.chatsystem.net.discovery.core.NetworkDiscoverer;
import fr.insa.chatsystem.net.discovery.models.ContactList;
import fr.insa.chatsystem.net.discovery.models.User;
import fr.insa.chatsystem.net.discovery.events.PseudoRequestMsg;
import fr.insa.chatsystem.net.messaging.api.Messenger;
import fr.insa.chatsystem.net.messaging.models.TextMsg;
import org.apache.logging.log4j.LogManager;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class HighLevelIntegrationTest {

    private static final int MESSAGING_PORT = 5678;

    @Test
    void connectAs_whenAlone_addsHostUserAndSetsConnected() throws Exception {
        ContactList contactList = resetContactList();
        int port = freeUdpPort();
        InetAddress localhost = localhost();
        User host = new User(UUID.randomUUID(), "host", User.Type.HOST, localhost, port);
        contactList.setHostUser(host);

        NetworkDiscoverer discoverer = new NetworkDiscoverer(host, LogManager.getLogger("test"), port);
        try {
            boolean connected = discoverer.connectAs("alice");

            assertTrue(connected, "connectAs should succeed when no peers respond");
            assertTrue(discoverer.isConnected(), "Discovery state should be CONNECTED after timeout");

            User stored = contactList.getUserFromUUID(host.getID());
            assertNotNull(stored, "Host user should be registered in ContactList");
            assertEquals("alice", stored.getPseudo(), "Host pseudo should match requested pseudo");
        } finally {
            try {
                discoverer.disconnect();
                discoverer.close();
            } finally {
                resetContactList();
            }
        }
    }

    @Test
    void updateDB_upsertsContactsAndPersistsPseudoChanges() throws Exception {
        ContactList contactList = resetContactList();
        createHostUser(contactList, MESSAGING_PORT);
        String session = newSessionId();
        Messenger messenger = new Messenger(contactList);

        try {
            DBFacade db = new DBFacade(messenger, session);
            UUID userId = UUID.randomUUID();
            UUID otherId = UUID.randomUUID();

            db.updateDB(List.of(
                    new Contact(userId, "alice"),
                    new Contact(otherId, "bob")
            ));
            db.updateDB(List.of(new Contact(userId, "alice2")));

            List<Contact> contacts = db.getAllContacts();
            assertEquals(2, contacts.size(), "DB should contain two distinct contacts");
            Contact updated = contacts.stream()
                    .filter(c -> c.getUserId().equals(userId))
                    .findFirst()
                    .orElseThrow();
            assertEquals("alice2", updated.getUsername(), "Pseudo should be updated for existing user");
        } finally {
            messenger.close();
            resetContactList();
        }
    }

    @Test
    void incomingTextMessage_persistsAndUpdatesChatroom() throws Exception {
        ContactList contactList = resetContactList();
        User host = createHostUser(contactList, MESSAGING_PORT);
        String session = newSessionId();
        Messenger messenger = new Messenger(contactList);
        SQLiteDatabase database = new SQLiteDatabase(session);
        DBEventsManager events = new DBEventsManager();
        MessageRepository messageRepository = new MessageRepository(database, events);
        ContactRepository contactRepository = new ContactRepository(database);
        ChatroomController controller = new ChatroomController(messenger, contactRepository, messageRepository, events);

        InetAddress localhost = localhost();
        UUID senderId = UUID.randomUUID();
        UUID msgId = UUID.randomUUID();
        TextMsg msg = new TextMsg(
                msgId,
                senderId,
                host.getID(),
                localhost,
                MESSAGING_PORT,
                localhost,
                MESSAGING_PORT,
                "hello",
                LocalDate.of(2024, 1, 1),
                LocalTime.of(12, 0)
        );

        try {
            controller.onTextMessageReceived(msg);

            Chatroom chatroom = controller.openChat(senderId);
            assertEquals(1, chatroom.getMessages().size(), "Chatroom should contain one message");
            Message inMemory = chatroom.getMessages().getFirst();
            assertEquals(msgId, inMemory.getId());
            assertEquals("hello", inMemory.getContent());
            assertEquals(Direction.RECEIVED, inMemory.getDirection());

            Chatroom reloaded = new Chatroom(senderId, messageRepository);
            reloaded.loadHistory();
            assertEquals(1, reloaded.getMessages().size(), "Persisted history should contain one message");
            Message persisted = reloaded.getMessages().getFirst();
            assertEquals(msgId, persisted.getId());
            assertEquals(Direction.RECEIVED, persisted.getDirection());
        } finally {
            messenger.close();
            try {


            } finally {
                resetContactList();
            }
        }
    }

    @Test
    void reactToMessage_persistsReaction() throws Exception {
        resetContactList();
        String session = newSessionId();
        SQLiteDatabase database = new SQLiteDatabase(session);
        DBEventsManager events = new DBEventsManager();
        MessageRepository messageRepository = new MessageRepository(database, events);

        UUID contactId = UUID.randomUUID();
        UUID msgId = UUID.randomUUID();
        messageRepository.saveMessage(
                msgId,
                contactId,
                "ping",
                Direction.RECEIVED,
                LocalDateTime.of(2024, 1, 1, 12, 0)
        );

        try {
            Chatroom chatroom = new Chatroom(contactId, messageRepository);
            chatroom.loadHistory();
            chatroom.reactToMessage(msgId, Reaction.HEART);

            Message updated = chatroom.getMessages().getFirst();
            assertEquals(Reaction.HEART, updated.getReaction(), "Reaction should be updated in memory");

            Chatroom reloaded = new Chatroom(contactId, messageRepository);
            reloaded.loadHistory();
            Message persisted = reloaded.getMessages().getFirst();
            assertEquals(Reaction.HEART, persisted.getReaction(), "Reaction should be persisted in SQLite");
        } finally {
            try {
                database.getConnection().close();
            } finally {
                resetContactList();
            }
        }
    }

    @Test
    void onPseudoValidated_archivesContactAndNotifiesListener() throws Exception {
        ContactList contactList = resetContactList();
        createHostUser(contactList, MESSAGING_PORT);
        String session = newSessionId();
        Messenger messenger = new Messenger(contactList);

        try {
            DBFacade db = new DBFacade(messenger, session);
            UUID userId = UUID.randomUUID();
            InetAddress localhost = localhost();
            PseudoRequestMsg msg = new PseudoRequestMsg(
                    userId,
                    "newPseudo",
                    null,
                    8888,
                    localhost,
                    9999
            );

            AtomicReference<Contact> notified = new AtomicReference<>();
            db.subscribe(new DBListener() {
                @Override
                public void onNewContact(Contact contact) {
                }

                @Override
                public void onMessageArchived(Message message) {
                }

                @Override
                public void onReactionArchived(Reaction reaction) {
                }

                @Override
                public void onPseudoChangedArchived(Contact contact) {
                    notified.set(contact);
                }
            });

            db.onPseudoValidated(msg);

            assertEquals("newPseudo", db.getPseudoFromUUID(userId), "DB should store the new pseudo");
            Contact received = notified.get();
            assertNotNull(received, "DB listener should be notified of pseudo change");
            assertEquals(userId, received.getUserId());
            assertEquals("newPseudo", received.getUsername());
        } finally {
            messenger.close();
            resetContactList();
        }
    }

    private static ContactList resetContactList() {
        try {
            Field instanceField = ContactList.class.getDeclaredField("instance");
            instanceField.setAccessible(true);
            instanceField.set(null, null);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to reset ContactList singleton", e);
        }
        return ContactList.getInstance();
    }

    private static User createHostUser(ContactList contactList, int port) throws Exception {
        User host = new User(UUID.randomUUID(), "host", User.Type.HOST, localhost(), port);
        contactList.setHostUser(host);
        return host;
    }

    private static InetAddress localhost() throws Exception {
        return InetAddress.getByName("127.0.0.1");
    }

    private static int freeUdpPort() throws Exception {
        try (DatagramSocket socket = new DatagramSocket(0)) {
            return socket.getLocalPort();
        }
    }

    private static String newSessionId() {
        return "test-" + UUID.randomUUID();
    }
}
