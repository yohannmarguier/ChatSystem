package fr.insa.chatsystem;

import fr.insa.chatsystem.net.discovery.core.NetworkDiscoverer;
import fr.insa.chatsystem.net.discovery.models.ContactList;
import fr.insa.chatsystem.net.discovery.models.User;
import fr.insa.chatsystem.net.messaging.Messenger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.*;

public final class AppMessaging {

    private static final Logger LOG = LogManager.getLogger(AppMessaging.class);

    private static final int DEFAULT_TCP_PORT = 5678;
    private static final int DEFAULT_DISCOVERY_PORT = NetworkDiscoverer.DEFAULT_DISCOVERY_PORT;

    public static void run(String[] args) throws Exception {
        if (args.length < 1 || args[0].isBlank()) {
            System.out.println("Usage: AppMessaging <pseudo> [tcpPort] [discoveryPort]");
            return;
        }

        String pseudo = args[0].trim();
        int tcpPort = (args.length >= 2) ? Integer.parseInt(args[1]) : DEFAULT_TCP_PORT;
        int discoveryPort = (args.length >= 3) ? Integer.parseInt(args[2]) : DEFAULT_DISCOVERY_PORT;

        InetAddress localAddr = pickBestLocalAddress();
        User host = new User(UUID.randomUUID(), pseudo, User.Type.HOST, localAddr, tcpPort);

        ContactList contactList = ContactList.getInstance();

        try (NetworkDiscoverer discoverer = new NetworkDiscoverer(host, LOG, discoveryPort)) {
            if (!discoverer.connectAs(pseudo)) {
                System.out.println("Discovery connection refused (pseudo already used?).");
                return;
            }

            Messenger messenger = new Messenger(contactList);

            System.out.println("Connected as '" + pseudo + "'. Type /help");
            runCli(discoverer, messenger, contactList);
        }
    }

    private static void runCli(NetworkDiscoverer discoverer, Messenger messenger, ContactList contactList) throws Exception {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));

        while (true) {
            System.out.print("> ");
            String line = in.readLine();
            if (line == null) return;

            line = line.trim();
            if (line.isEmpty()) continue;

            if (line.equals("/help")) {
                System.out.println("""
                        Commands:
                          /who                     list connected users (pseudo + uuid)
                          /send <uuid> <text...>    send a text message
                          /pseudo <newPseudo>       request pseudo change
                          /state                    print discovery state
                          /quit                     exit
                        """);
                continue;
            }

            if (line.equals("/who")) {
                printConnectedUsers(contactList);
                continue;
            }

            if (line.equals("/state")) {
                System.out.println("Discovery state: " + discoverer.getState());
                continue;
            }

            if (line.equals("/quit")) {
                discoverer.disconnect();
                return;
            }

            if (line.startsWith("/pseudo ")) {
                String newPseudo = line.substring("/pseudo ".length()).trim();
                if (newPseudo.isEmpty()) {
                    System.out.println("Usage: /pseudo <newPseudo>");
                    continue;
                }
                boolean ok = discoverer.changePseudo(newPseudo);
                System.out.println(ok ? "Pseudo accepted: " + newPseudo : "Pseudo rejected.");
                continue;
            }

            if (line.startsWith("/send ")) {
                String rest = line.substring("/send ".length()).trim();
                int space = rest.indexOf(' ');
                if (space <= 0) {
                    System.out.println("Usage: /send <uuid> <text...>");
                    continue;
                }

                String uuidStr = rest.substring(0, space).trim();
                String text = rest.substring(space + 1).trim();
                if (text.isEmpty()) {
                    System.out.println("Message is empty.");
                    continue;
                }

                UUID target;
                try {
                    target = UUID.fromString(uuidStr);
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid UUID: " + uuidStr);
                    continue;
                }

                boolean ok = messenger.sendMessage(target, text);
                System.out.println(ok ? "Sent." : "Failed (unknown peer in ContactList or TCP error).");
                continue;
            }

            System.out.println("Unknown command. Type /help");
        }
    }

    private static void printConnectedUsers(ContactList contactList) {
        Iterable<User> users = listUsersReflectively(contactList);
        User host = getHostUserReflectively(contactList);

        int count = 0;
        for (User u : users) {
            count++;
            boolean isYou = (host != null && Objects.equals(u.getID(), host.getID()));
            System.out.println(" - " + u.getPseudo() + " | " + u.getID() + (isYou ? " (you)" : ""));
        }

        if (count == 0) {
            System.out.println("(no users found in ContactList)");
        }
    }

    /**
     * We don't know your ContactList public API here, so we try common getters.
     * This keeps AppMessaging decoupled (and avoids poking internal structures).
     */
    @SuppressWarnings("unchecked")
    private static Iterable<User> listUsersReflectively(ContactList contactList) {
        String[] candidates = {
                "getUsers", "getAllUsers", "users", "values", "asList", "list", "getConnectedUsers"
        };

        for (String name : candidates) {
            try {
                Method m = contactList.getClass().getMethod(name);
                Object res = m.invoke(contactList);

                if (res instanceof Map<?, ?> map) {
                    return (Collection<User>) map.values();
                }
                if (res instanceof Collection<?> col) {
                    return (Collection<User>) col;
                }
                if (res instanceof Iterable<?> it) {
                    return (Iterable<User>) it;
                }
            } catch (NoSuchMethodException ignored) {
                // try next
            } catch (Exception e) {
                break;
            }
        }

        // Last-resort fallback: at least show the host if available.
        User host = getHostUserReflectively(contactList);
        return (host != null) ? List.of(host) : List.of();
    }

    private static User getHostUserReflectively(ContactList contactList) {
        try {
            Method m = contactList.getClass().getMethod("getHostUser");
            Object res = m.invoke(contactList);
            return (User) res;
        } catch (Exception e) {
            return null;
        }
    }

    private static InetAddress pickBestLocalAddress() throws Exception {
        Enumeration<NetworkInterface> ifaces = NetworkInterface.getNetworkInterfaces();
        while (ifaces.hasMoreElements()) {
            NetworkInterface ni = ifaces.nextElement();
            if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) continue;

            Enumeration<InetAddress> addrs = ni.getInetAddresses();
            while (addrs.hasMoreElements()) {
                InetAddress a = addrs.nextElement();
                if (a.isLoopbackAddress() || a.isLinkLocalAddress()) continue;
                return a;
            }
        }
        return InetAddress.getLocalHost();
    }
}