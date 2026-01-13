//package fr.insa.chatsystem.tempapps;
//
//import fr.insa.chatsystem.App;
//import fr.insa.chatsystem.db.ContactRepository;
//import fr.insa.chatsystem.db.MessageRepository;
//import fr.insa.chatsystem.db.SQLiteDatabase;
//import fr.insa.chatsystem.db.controllers.ChatroomController;
//import fr.insa.chatsystem.db.events.DBEventsManager;
//import fr.insa.chatsystem.db.models.Chatroom;
//import fr.insa.chatsystem.db.models.Contact;
//import fr.insa.chatsystem.db.models.Reaction;
//import fr.insa.chatsystem.db.models.Message;
//import fr.insa.chatsystem.net.discovery.core.NetworkDiscoverer;
//import fr.insa.chatsystem.net.discovery.models.ContactList;
//import fr.insa.chatsystem.net.discovery.models.User;
//import fr.insa.chatsystem.net.messaging.api.Messenger;
//import fr.insa.chatsystem.net.messaging.events.MessagingEventManager;
//import fr.insa.chatsystem.net.messaging.models.TextMsg;
//import org.apache.logging.log4j.LogManager;
//import org.apache.logging.log4j.Logger;
//
//import java.io.IOException;
//import java.net.Inet4Address;
//import java.net.InetAddress;
//import java.net.NetworkInterface;
//import java.net.SocketException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.sql.SQLException;
//import java.time.LocalDate;
//import java.time.LocalTime;
//import java.util.*;
//
///**
// * CLI entry point for ChatSystem.
// *
// * Responsibilities:
// *  - Parse CLI arguments (id + optional port)
// *  - Pick a local IPv4 address to bind/announce the host
// *  - Connect to the discovery network with a pseudonym
// *  - Run a tiny command loop (quit/np/ls/status/help)
// *
// * Note: this class is intentionally "glue code" (orchestration), not business logic.
// */
//public class DiscoveryApp {
//
//    /** Path to the UUID */
//    private static final Path UUID_PATH = Paths.get("uuid.txt");
//
//    private static UUID loadOrCreateUUID() {
//        try {
//            if (Files.exists(UUID_PATH)) {
//                return UUID.fromString(Files.readString(UUID_PATH).trim());
//            }
//
//            UUID uuid = UUID.randomUUID();
//            Files.writeString(UUID_PATH, uuid.toString());
//            return uuid;
//
//        } catch (IOException | IllegalArgumentException e) {
//            throw new IllegalStateException("Unable to load or create client UUID", e);
//        }
//    }
//
//    /** Logger used mainly for error reporting in utilities (network enumeration, shutdown, etc.). */
//    private static final Logger LOG = LogManager.getLogger(App.class);
//
//    /** Default UDP port used by the application if none is provided in CLI args. */
//    private static final int DEFAULT_PORT = 8888;
//
//    /** Utility class: no instances. */
//    private DiscoveryApp() { /* no instance */ }
//
//    /**
//     * Program entry point.
//     *
//     * Flow:
//     *  1) Parse CLI arguments (id + optional port)
//     *  2) Discover a local IPv4 address (non-loopback)
//     *  3) Create the host User + NetworkDiscoverer
//     *  4) Ask for a pseudonym and connect
//     *  5) Run command loop until quit
//     */
//    public static void start(String[] args) {
//        // Parse command-line configuration (strict and explicit).
//        CliConfig cfg = CliConfig.parseOrExit(args);
//
//        // Find a usable local IPv4 address (needed to identify this host in the network).
//        InetAddress localIp = findLocalIpv4()
//                .orElseThrow(() -> new IllegalStateException(
//                        "No suitable IPv4 address found (non-loopback)."));
//
//        System.out.println("Own Address: " + localIp.getHostAddress());
//        System.out.println("\nChatSystem Starting\n");
//
//        // Build host representation (pseudo is resolved later by promptAndConnect()).
//        UUID clientUUID = loadOrCreateUUID();
//        System.out.println("Client UUID: " + clientUUID);
//
//        User hostUser = new User(
//            clientUUID,
//            "Guest",
//            User.Type.HOST,
//            localIp,
//            cfg.port()
//        );
//
//        // Discovery facade: handles join/change pseudo/disconnect + events/state.
//        NetworkDiscoverer discoverer = new NetworkDiscoverer(hostUser, LOG);
//
//        // Messaging + persistence wiring for chatrooms.
//        SQLiteDatabase database = initDatabase();
//        DBEventsManager eventsManager = new DBEventsManager();
//        ContactRepository contactRepository = new ContactRepository(database);
//        MessageRepository messageRepository = new MessageRepository(database, eventsManager);
//        MessagingEventManager eventManager = new MessagingEventManager();
//        Messenger messenger = new Messenger(ContactList.getInstance());
//        ChatroomController chatroomController = new ChatroomController(
//            messenger,
//            contactRepository,
//            messageRepository,
//                eventsManager
//        );
//
//        // Ensure we disconnect cleanly even on Ctrl+C / JVM shutdown.
//        Runtime.getRuntime().addShutdownHook(
//            new Thread(() -> {
//                safeDisconnect(discoverer, messenger);
//            })
//        );
//
//        // Console input loop (Scanner is closed automatically).
//        try (Scanner scanner = new Scanner(System.in)) {
//            // Keep asking until a unique and valid pseudo is accepted by the network.
//            String pseudonym = promptAndConnect(scanner, discoverer);
//
//            // Interactive command loop.
//            commandLoop(scanner, discoverer, pseudonym, chatroomController, contactRepository, messenger);
//        }
//    }
//
//    /**
//     * Prompts the user for a pseudonym and tries to connect to the network.
//     * Repeats until the pseudonym is non-empty and accepted by the discovery service.
//     *
//     * @return the accepted pseudonym (guaranteed to be non-blank)
//     */
//    private static String promptAndConnect(Scanner scanner, NetworkDiscoverer discoverer) {
//        while (true) {
//            System.out.println("---------------------------------------------------------------------------");
//            System.out.print("Enter a pseudonym: ");
//
//            // trim() avoids treating "   " as a pseudo.
//            String pseudo = scanner.nextLine().trim();
//
//            // Reject empty pseudo early (avoid network requests for obviously invalid input).
//            if (pseudo.isBlank()) {
//                System.out.println("Pseudonym cannot be empty.");
//                continue;
//            }
//
//            // connectAs() returns false if pseudo is already used or rejected by the protocol.
//            if (discoverer.connectAs(pseudo)) {
//                return pseudo;
//            }
//
//            System.out.println("Pseudo already used. Try another one.");
//        }
//    }
//
//    /**
//     * Main REPL-like loop: reads a line, parses it into tokens, and executes commands.
//     *
//     * Commands:
//     *  - quit                 : disconnect and exit
//     *  - np <new-pseudonym>   : request pseudonym change
//     *  - ls                   : print current contact list
//     *  - status               : print current discovery state
//     *  - help                 : print available commands
//     *
//     * Note: pseudonym is kept as a local prompt label and updated when np succeeds.
//     */
//    private static void commandLoop(
//            Scanner scanner,
//            NetworkDiscoverer discoverer,
//            String pseudonym,
//            ChatroomController chatroomController,
//            ContactRepository contactRepository,
//            Messenger messenger
//    ) {
//        boolean running = true;
//
//        while (running) {
//            // Prompt shows current pseudo (purely UI).
//            System.out.print(pseudonym + ">> ");
//
//            // Read command line and normalize spaces.
//            String line = scanner.nextLine().trim();
//            if (line.isEmpty()) continue; // ignore empty lines
//
//            // Split on one-or-more whitespace to support multiple spaces.
//            String[] parts = line.split("\\s+");
//            String cmd = parts[0];
//
//            switch (cmd) {
//                case "quit" -> {
//                    // Explicit disconnect before leaving.
//                    running = false;
//                    messenger.close();
//                    discoverer.disconnect();
//                }
//
//                case "np" -> {
//                    // Pseudo change requires exactly one argument.
//                    if (parts.length != 2) {
//                        System.out.println("Usage: np <new-pseudonym>");
//                        break;
//                    }
//
//                    String newPseudo = parts[1].trim();
//                    if (newPseudo.isBlank()) {
//                        System.out.println("New pseudonym cannot be empty.");
//                        break;
//                    }
//
//                    // Ask the discovery layer to negotiate pseudo change.
//                    boolean ok = discoverer.changePseudo(newPseudo);
//                    if (ok) {
//                        // Update prompt label only if accepted.
//                        pseudonym = newPseudo;
//                        System.out.println("New pseudonym accepted.");
//                    } else {
//                        System.out.println("New pseudonym not accepted.");
//                    }
//                }
//
//                case "ls" -> {
//                    // Displays known contacts. (Currently uses singleton ContactList.)
//                    ContactList.getInstance().print();
//                }
//
//                case "status" -> {
//                    // Print the current discovery state (depends on your discoverer implementation).
//                    System.out.println(discoverer.getState());
//                }
//
//                case "msg" -> {
//                    if (parts.length < 3) {
//                        System.out.println("Usage: msg <user-id> <content>");
//                        break;
//                    }
//
//                    UUID targetId = UUID.fromString(parts[1]);
//
//                    Contact contact = resolveContact(targetId, contactRepository);
//                    if (contact == null) {
//                        System.out.println("Unknown user id " + targetId + ". Use ls to list peers.");
//                        break;
//                    }
//
//                    String content = extractContent(parts, 2);
//                    if (content.isBlank()) {
//                        System.out.println("Message content cannot be empty.");
//                        break;
//                    }
//
//                    chatroomController.sendMessage(UUID.randomUUID(),contact.getUserId(), content);
//                    System.out.println("Message sent to " + contact.getUsername());
//                }
//
//                case "history" -> {
//                    if (parts.length != 2) {
//                        System.out.println("Usage: history <user-id>");
//                        break;
//                    }
//
//                    UUID targetId = UUID.fromString(parts[1]);
//
//                    Contact contact = resolveContact(targetId, contactRepository);
//                    if (contact == null) {
//                        System.out.println("No contact found for id " + targetId + ".");
//                        break;
//                    }
//
//                    Chatroom chatroom = chatroomController.openChat(contact);
//                    chatroom.loadHistory();
//
//                    List<Message> messages = chatroom.getMessages();
//                    if (messages.isEmpty()) {
//                        System.out.println("No messages with user " + contact.getUsername());
//                        break;
//                    }
//
//                    messages.forEach(m -> {
//                        String reaction = m.getReaction() == Reaction.NONE
//                            ? "NONE"
//                            : m.getReaction().name();
//                        System.out.println("[id=" + m.getId() + "] [" + m.getTimestamp() + "] "
//                            + m.getDirection() + " (" + reaction + ") - " + m.getContent());
//                    });
//                }
//
//                case "recv" -> {
//                    if (parts.length < 3) {
//                        System.out.println("Usage: recv <user-id> <content>");
//                        break;
//                    }
//
//                    UUID senderId = UUID.fromString(parts[1]);
//
//                    String content = extractContent(parts, 2);
//                    if (content.isBlank()) {
//                        System.out.println("Message content cannot be empty.");
//                        break;
//                    }
//
//                    Contact contact = resolveContact(senderId, contactRepository);
//                    if (contact == null) {
//                        User user = ContactList.getInstance().getUserFromUUID(senderId);
//                        String pseudo = (user != null) ? user.getPseudo() : "user-" + senderId;
//                        contact = new Contact(senderId, pseudo);
//                    }
//
//                    contactRepository.upsertContact(contact);
//
//                    TextMsg msg = new TextMsg(
//                        senderId,
//                        null,
//                        DEFAULT_PORT,
//                        InetAddress.getLoopbackAddress(),
//                        DEFAULT_PORT,
//                        content,
//                            LocalDate.now(),
//                            LocalTime.now()
//                    );
//
//                    chatroomController.onTextMessageReceived(msg);
//                    System.out.println("Simulated incoming message from " + contact.getUsername());
//                }
//
//                case "help" -> printHelp();
//
//                case "tcp" -> {
//                    // Délègue à un mini-programme TCP (il réutilise le même Scanner).
//                    String[] tcpArgs = Arrays.copyOfRange(parts, 1, parts.length);
//                    TcpCliApp.run(scanner, tcpArgs);
//                }
//
//                case "react" -> {
//                    if (parts.length < 4) {
//                        System.out.println("Usage: react <user-id> <message-id> <reaction>");
//                        break;
//                    }
//
//                    UUID targetId = UUID.fromString(parts[1]);
//                    long messageId = parseMessageId(parts[2]);
//                    if (messageId < 0) {
//                        break;
//                    }
//
//                    Reaction reaction = parseReaction(parts[3]);
//                    if (reaction == null) {
//                        break;
//                    }
//
//                    Contact contact = resolveContact(targetId, contactRepository);
//                    if (contact == null) {
//                        System.out.println("Unknown user id " + targetId + ". Use ls to list peers.");
//                        break;
//                    }
//
//                    Chatroom chatroom = chatroomController.openChat(contact);
//                    chatroom.loadHistory();
//
//                    try {
//                        chatroom.reactToMessage(messageId, reaction);
//                        if (!canSendMessageId(messageId)) {
//                            System.out.println("Reaction updated locally but message id is too large to send.");
//                            break;
//                        }
//
//                        boolean sent = messenger.reactToMsg(targetId, (int) messageId, reaction.name());
//                        if (sent) {
//                            System.out.println("Reaction updated for message " + messageId);
//                        } else {
//                            System.out.println("Failed to send reaction to peer.");
//                        }
//                    } catch (IllegalArgumentException e) {
//                        System.out.println(e.getMessage());
//                    }
//                }
//
//                default -> System.out.println("Invalid command. Type `help`.");
//            }
//        }
//    }
//
//    /** Prints the command list for the CLI. */
//    private static void printHelp() {
//                System.out.println("""
//                Commands:
//                  help                  Show this help
//                  ls                    List contacts
//                  np <new-pseudonym>    Change your pseudonym
//                  status                Print discovery state
//                  msg <user-id> <msg>   Send a text message to user
//                  recv <user-id> <msg>  Simulate an incoming text message
//                  history <user-id>     Show conversation history
//                  quit                  Disconnect and exit
//                  tcp -p <port>             Start TCP server on port
//                  tcp -s <host> <port>      Connect as TCP client
//                  react <user-id> <message-id> <reaction>    React to message
//                """);
//    }
//
//    private static String extractContent(String[] parts, int startIndex) {
//        return String.join(" ", Arrays.copyOfRange(parts, startIndex, parts.length));
//    }
//
//    private static long parseMessageId(String raw) {
//        try {
//            return Long.parseLong(raw);
//        } catch (NumberFormatException e) {
//            System.out.println("Message id must be a number.");
//            return -1L;
//        }
//    }
//
//    private static Reaction parseReaction(String raw) {
//        String normalized = raw.trim().toUpperCase(Locale.ROOT);
//        try {
//            return Reaction.valueOf(normalized);
//        } catch (IllegalArgumentException e) {
//            for (Reaction reaction : Reaction.values()) {
//                if (reaction.getEmoji().equals(raw)) {
//                    return reaction;
//                }
//            }
//            System.out.println("Unknown reaction: " + raw + ". Allowed: " + Arrays.toString(Reaction.values()));
//            return null;
//        }
//    }
//
//    private static boolean canSendMessageId(long messageId) {
//        return messageId >= Integer.MIN_VALUE && messageId <= Integer.MAX_VALUE;
//    }
//
//    private static Contact resolveContact(UUID userId, ContactRepository contactRepository) {
//        return contactRepository
//            .findByUserId(userId)
//            .orElseGet(() -> {
//                User user = ContactList.getInstance().getUserFromUUID(userId);
//                return user != null ? toContact(user) : null;
//            });
//    }
//
//    private static Contact toContact(User user) {
//        return new Contact(user.getID(), user.getPseudo());
//    }
//
//    private static SQLiteDatabase initDatabase() {
//        try {
//            return new SQLiteDatabase();
//        } catch (SQLException e) {
//            throw new IllegalStateException("Failed to initialize SQLite database", e);
//        }
//    }
//
//    /**
//     * Disconnect wrapper used by the shutdown hook.
//     * We never want the JVM shutdown to crash because of a disconnect exception.
//     */
//    private static void safeDisconnect(NetworkDiscoverer discoverer, Messenger messenger) {
//        try {
//            messenger.close();
//            discoverer.disconnect();
//        } catch (Exception e) {
//            LOG.warn("Error during shutdown disconnect", e);
//        }
//    }
//
//    /**
//     * Finds a "reasonable" local IPv4 address to identify/bind this host.
//     *
//     * Selection rules:
//     *  - consider only interfaces that are up
//     *  - ignore loopback and virtual interfaces
//     *  - consider only IPv4 addresses
//     *  - prefer site-local addresses (LAN ranges like 192.168.x.x / 10.x.x.x / 172.16-31.x.x)
//     *
//     * @return Optional.empty() if none found or if interface enumeration fails
//     */
//    private static Optional<InetAddress> findLocalIpv4() {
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
//    }
//
//    /**
//     * Minimal strict CLI parsing.
//     *
//     * Supported usage:
//     *   java App <id> [port]
//     *
//     * Where:
//     *  - id   : integer identifier of the host user (your app-level concept)
//     *  - port : UDP port (1..65535), defaults to DEFAULT_PORT
//     *
//     * This record is intentionally small: it prevents "args[] soup" inside main().
//     */
//    private record CliConfig(int id, int port) {
//
//        /**
//         * Parses args or exits the program with a usage message.
//         *
//         * @param args raw CLI arguments
//         * @return a valid CliConfig
//         */
//        static CliConfig parseOrExit(String[] args) {
//            // Strict arity: either 1 arg (id) or 2 args (id + port).
//            if (args.length < 1 || args.length > 2) {
//                exitUsage();
//            }
//
//            int id = parseIntOrExit(args[0], "id");
//            int port = (args.length == 2) ? parsePortOrExit(args[1]) : DEFAULT_PORT;
//
//            return new CliConfig(id, port);
//        }
//
//        /** Parses and validates a UDP port or exits. */
//        private static int parsePortOrExit(String raw) {
//            int p = parseIntOrExit(raw, "port");
//            if (p <= 0 || p > 65535) {
//                System.err.println("Invalid port: " + p);
//                exitUsage();
//            }
//            return p;
//        }
//
//        /** Parses an integer or exits with a clear message. */
//        private static int parseIntOrExit(String raw, String name) {
//            try {
//                return Integer.parseInt(raw);
//            } catch (NumberFormatException e) {
//                System.err.println("Invalid " + name + ": " + raw);
//                exitUsage();
//                return -1; // unreachable (System.exit)
//            }
//        }
//
//        /** Prints usage and stops the program (fail-fast). */
//        private static void exitUsage() {
//            System.err.println("Usage: java App <id> [port]");
//            System.err.println("Example: java App 42 8888");
//            System.exit(1);
//        }
//    }
//}
