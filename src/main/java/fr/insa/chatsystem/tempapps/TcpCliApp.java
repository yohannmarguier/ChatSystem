package fr.insa.chatsystem.tempapps;

import fr.insa.chatsystem.net.transport.tcp.controllers.InterfaceTCP;
import fr.insa.chatsystem.net.transport.tcp.events.TCPListener;
import fr.insa.chatsystem.net.transport.tcp.models.ConnectionInfo;
import fr.insa.chatsystem.net.transport.tcp.models.DisconnectReason;
import fr.insa.chatsystem.net.transport.tcp.models.TCPFrame;

import java.util.*;

public final class TcpCliApp {

    private TcpCliApp() {}

    public static void run(Scanner scanner, String[] args) {
        if (args.length == 0) {
            printUsage();
            return;
        }

        InterfaceTCP tcp = new InterfaceTCP() {
            @Override
            public void onMessage(ConnectionInfo c, TCPFrame frame) {

            }
        };

        // Connexions vues côté CLI (pour pouvoir "use <uuid>" / "conns")
        Map<UUID, ConnectionInfo> known = new LinkedHashMap<>();
        UUID active = null;

        tcp.subscribe(new TCPListener() {
            @Override
            public void onClientConnected(ConnectionInfo c) {
                known.put(c.id(), c);
                System.out.println("[TCP] connected: " + pretty(c));
            }

            @Override
            public void onClientDisconnected(ConnectionInfo c, DisconnectReason reason) {
                known.remove(c.id());
                System.out.println("[TCP] disconnected: " + pretty(c) + " (" + reason + ")");
            }

            @Override
            public void onMessage(ConnectionInfo c, TCPFrame frame) {
                // Affichage minimal: type + payload UTF-8
                System.out.println("[TCP] " + c.id() + " -> " + frame.type() + ": " + safeUtf8(frame));
            }

            @Override
            public void onError(Throwable error, ConnectionInfo c) {
                if (c == null) System.out.println("[TCP] error: " + error);
                else System.out.println("[TCP] error on " + pretty(c) + ": " + error);
            }
        });

        try {
            // ------- Mode server: tcp -p <port>
            if (args.length == 2 && "-p".equals(args[0])) {
                int port = parsePortOrThrow(args[1]);
                tcp.startServer(port);
                System.out.println("[TCP] server started on port " + port);

                // ------- Mode client: tcp -s <host> <port>
            } else if (args.length == 3 && "-s".equals(args[0])) {
                String host = args[1];
                int port = parsePortOrThrow(args[2]);
                UUID id = tcp.connect(host, port);
                active = id; // par défaut, on "use" la connexion créée
                System.out.println("[TCP] connected to " + host + ":" + port + " (id=" + id + ")");

            } else {
                printUsage();
                tcp.stop();
                return;
            }

            // Mini REPL TCP
            System.out.println("""
                    [TCP] Commands:
                      help                     Show commands
                      conns                    List connections
                      use <uuid>               Select active connection
                      send <text>              Send TEXT to active connection
                      broadcast <text>         Send TEXT to all connections
                      back                     Return to discovery prompt
                    """);

            while (true) {
                System.out.print("tcp>> ");
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\s+", 2);
                String cmd = parts[0];

                switch (cmd) {
                    case "help" -> System.out.println("""
                            help
                            conns
                            use <uuid>
                            send <text>
                            broadcast <text>
                            back
                            """);

                    case "conns" -> {
                        if (known.isEmpty()) {
                            System.out.println("[TCP] no connections.");
                            break;
                        }
                        for (ConnectionInfo c : known.values()) {
                            String marker = (active != null && active.equals(c.id())) ? " *" : "";
                            System.out.println(" - " + pretty(c) + marker);
                        }
                    }

                    case "use" -> {
                        if (parts.length < 2) {
                            System.out.println("Usage: use <uuid>");
                            break;
                        }
                        try {
                            UUID id = UUID.fromString(parts[1].trim());
                            if (!known.containsKey(id)) {
                                System.out.println("[TCP] unknown connection: " + id);
                                break;
                            }
                            active = id;
                            System.out.println("[TCP] active = " + id);
                        } catch (IllegalArgumentException e) {
                            System.out.println("[TCP] invalid uuid.");
                        }
                    }

                    case "send" -> {
                        if (parts.length < 2 || parts[1].isBlank()) {
                            System.out.println("Usage: send <text>");
                            break;
                        }
                        if (active == null) {
                            System.out.println("[TCP] no active connection. Use `conns` then `use <uuid>`.");
                            break;
                        }
                        TCPFrame frame = TCPFrame.ofText("TEXT", parts[1]);
                        tcp.send(active, frame);
                    }

                    case "broadcast" -> {
                        if (parts.length < 2 || parts[1].isBlank()) {
                            System.out.println("Usage: broadcast <text>");
                            break;
                        }
                        TCPFrame frame = TCPFrame.ofText("TEXT", parts[1]);
                        tcp.broadcast(frame);
                    }

                    case "back" -> {
                        tcp.stop();
                        return;
                    }

                    default -> System.out.println("[TCP] unknown command. Type `help`.");
                }
            }

        } catch (Exception e) {
            System.out.println("[TCP] failed: " + e.getMessage());
            try { tcp.stop(); } catch (Exception ignored) {}
        }
    }

    private static void printUsage() {
        System.out.println("""
                Usage:
                  tcp -p <port>           Start TCP server on port
                  tcp -s <host> <port>    Connect as TCP client
                """);
    }

    private static int parsePortOrThrow(String raw) {
        int p;
        try { p = Integer.parseInt(raw); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Invalid port: " + raw); }
        if (p <= 0 || p > 65535) throw new IllegalArgumentException("Invalid port: " + p);
        return p;
    }

    private static String pretty(ConnectionInfo c) {
        return c.id() + " " + c.address().getHostAddress() + ":" + c.port();
    }

    private static String safeUtf8(TCPFrame frame) {
        try { return frame.payloadAsUtf8(); }
        catch (Exception e) { return "<non-utf8 payload, size=" + frame.payload().length + ">"; }
    }
}
