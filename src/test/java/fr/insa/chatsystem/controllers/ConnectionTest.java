//package fr.insa.chatsystem.controllers;
//
//import fr.insa.chatsystem.net.discovery.models.ContactList;
//import org.junit.jupiter.api.AfterEach;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.net.*;
//import java.nio.charset.StandardCharsets;
//import java.util.concurrent.TimeUnit;
//
//import static org.junit.jupiter.api.Assertions.*;
//
///**
// * Integration-style tests for the Connection controller.
// *
// * What we validate:
// *  - start(): opens UDP, performs initial handshake receive, flips isConnected=true,
// *             then enters the listening loop (isListening=true).
// *  - stop(): closes sockets so the port is freed and can be rebound.
// *  - isConnected(): false before start, becomes true during/after start sequence.
// *  - isListening(): true while in the listening loop, false after we explicitly flip it down.
// *
// * Test strategy:
// *  - We run Connection.start(...) in a background thread because it blocks in waitingConnection().
// *  - We proactively send an "init-connection" datagram to the listener port to avoid the 5s timeout,
// *    which makes start() progress quickly to the listening loop (and set isConnected=true).
// *  - We clear the ContactList singleton before each test to isolate state.
// */
//class ConnectionTest {
//
//    private Thread startThread;
//    private Connection connectionUnderTest;
//
//    @BeforeEach
//    void resetContactList() {
//        // Ensure ContactList singleton is empty before each test.
//        ContactList.getInstance().copyFromString("");
//    }
//
//    @AfterEach
//    void tearDown() throws Exception {
//        // Best-effort shutdown for a started connection.
//        if (connectionUnderTest != null) {
//            try {
//                connectionUnderTest.stop();
//            } catch (Throwable ignored) {}
//            // Explicitly break the busy loop to allow the start thread to exit.
//            connectionUnderTest.isListening = false;
//        }
//        if (startThread != null) {
//            startThread.join(1500);
//        }
//    }
//
//    /* ------------------------ Helpers ------------------------ */
//
//    /**
//     * Reserve a free UDP port by binding to port 0 on loopback, retrieving the actual port,
//     * then releasing it so tests can reuse it immediately.
//     */
//    private static int reserveFreeUdpPort() throws Exception {
//        try (DatagramSocket s = new DatagramSocket(0, InetAddress.getLoopbackAddress())) {
//            return s.getLocalPort();
//        }
//    }
//
//    /**
//     * Fire-and-forget "init-connection" UDP datagram to (127.0.0.1, port).
//     * This triggers the server-side branch in processInPacket(), so the client-side
//     * receive returns quickly (no 5s timeout).
//     */
//    private static void sendInitConnection(int port, int id, String pseudo) throws Exception {
//        String payload = "[init-connection]?&id=" + id + "&pseudo=" + pseudo + "&port=" + port;
//        byte[] buf = payload.getBytes(StandardCharsets.UTF_8);
//        try (DatagramSocket sender = new DatagramSocket(0, InetAddress.getLoopbackAddress())) {
//            DatagramPacket pkt = new DatagramPacket(buf, buf.length,
//                    InetAddress.getByName("127.0.0.1"), port);
//            sender.send(pkt);
//        }
//    }
//
//    /**
//     * Start Connection.start(...) on a background thread to avoid blocking the test thread.
//     */
//    private static Thread runStartAsync(Connection c, int id, String pseudo) {
//        Thread t = new Thread(() -> {
//            try {
//                c.start(id, pseudo);
//            } catch (Exception e) {
//                // We don't rethrow here; assertions will be done in the test thread.
//                // If something goes wrong, the test can still inspect flags/port behavior.
//            }
//        }, "Connection-start-thread");
//        t.setDaemon(true);
//        t.start();
//        return t;
//    }
//
//    /* -------------------------- Tests -------------------------- */
//
//    @Test
//    void start() throws Exception {
//        // Arrange: choose a free UDP port and build the controller on that port.
//        int port = reserveFreeUdpPort();
//        connectionUnderTest = new Connection(port);
//
//        // Initially, not connected and not listening.
//        assertFalse(connectionUnderTest.isConnected());
//        assertFalse(connectionUnderTest.isListening());
//
//        // Act: run start(...) on a background thread (it will block in waitingConnection()).
//        startThread = runStartAsync(connectionUnderTest, 123, "hostA");
//
//        // Send an "init-connection" datagram so the initial receive returns immediately
//        // (otherwise we would wait 5 seconds for the timeout).
//        // We may need a tiny delay for listener to bind; retry a few times if needed.
//        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
//        boolean injected = false;
//        while (System.nanoTime() < deadline && !connectionUnderTest.isConnected()) {
//            try {
//                sendInitConnection(port, 999, "peerX");
//                injected = true;
//                // Give the start thread a breath to process the packet
//                Thread.sleep(50);
//            } catch (Throwable ignored) {}
//        }
//        assertTrue(injected, "Test failed to inject init-connection packet");
//
//        // Assert: the connection should now be marked as connected and listening.
//        assertTrue(connectionUnderTest.isConnected(), "start() should flip isConnected=true after initial exchange");
//        assertTrue(connectionUnderTest.isListening(), "waitingConnection() should set isListening=true");
//
//        // Cleanup: allow the start thread to exit and close sockets.
//        connectionUnderTest.isListening = false; // break the busy loop
//        connectionUnderTest.stop();
//        startThread.join(1500);
//    }
//
//    @Test
//    void stop() throws Exception {
//        int port = reserveFreeUdpPort();
//        connectionUnderTest = new Connection(port);
//        startThread = runStartAsync(connectionUnderTest, 1, "hostB");
//
//        // Speed up startup with an injected packet; wait until connected & listening.
//        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
//        while (System.nanoTime() < deadline && !connectionUnderTest.isConnected()) {
//            try { sendInitConnection(port, 42, "peerY"); } catch (Throwable ignored) {}
//            Thread.sleep(30);
//        }
//        assertTrue(connectionUnderTest.isConnected(), "Connection should be connected before stopping");
//        assertTrue(connectionUnderTest.isListening(), "Connection should be in listening loop before stopping");
//
//        // Act: call stop() — sockets should be closed and the port freed.
//        connectionUnderTest.stop();
//
//        // Assert (subtle): after stop(), binding a DatagramSocket on the same port should succeed,
//        // which proves the listener socket has been actually closed.
//        try (DatagramSocket probe = new DatagramSocket(port, InetAddress.getLoopbackAddress())) {
//            // success to bind means the port is freed
//            assertTrue(probe.isBound(), "Port should be free and bindable after stop()");
//        }
//
//        // Exit the waiting loop and join
//        connectionUnderTest.isListening = false;
//        startThread.join(1500);
//    }
//
//    @Test
//    void isConnected() throws Exception {
//        int port = reserveFreeUdpPort();
//        connectionUnderTest = new Connection(port);
//
//        // Before start(): false
//        assertFalse(connectionUnderTest.isConnected());
//
//        // Start asynchronously and inject an init-connection to skip the 5s timeout.
//        startThread = runStartAsync(connectionUnderTest, 7, "hostC");
//        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
//        while (System.nanoTime() < deadline && !connectionUnderTest.isConnected()) {
//            try { sendInitConnection(port, 100, "peerZ"); } catch (Throwable ignored) {}
//            Thread.sleep(40);
//        }
//
//        // After initial exchange: true
//        assertTrue(connectionUnderTest.isConnected(), "isConnected should become true during start()");
//
//        // Clean exit
//        connectionUnderTest.isListening = false;
//        connectionUnderTest.stop();
//        startThread.join(1500);
//    }
//
//    @Test
//    void isListening() throws Exception {
//        int port = reserveFreeUdpPort();
//        connectionUnderTest = new Connection(port);
//
//        // Initially false
//        assertFalse(connectionUnderTest.isListening());
//
//        // Start in background, then inject to progress to the loop
//        startThread = runStartAsync(connectionUnderTest, 9, "hostD");
//        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
//        while (System.nanoTime() < deadline && !connectionUnderTest.isConnected()) {
//            try { sendInitConnection(port, 200, "peerW"); } catch (Throwable ignored) {}
//            Thread.sleep(40);
//        }
//        assertTrue(connectionUnderTest.isListening(), "Should be true while waitingConnection() loop runs");
//
//        // Flip it down to let the loop exit
//        connectionUnderTest.isListening = false;
//        connectionUnderTest.stop();
//        startThread.join(1500);
//
//        // After loop break, flag should be false
//        assertFalse(connectionUnderTest.isListening(), "Should be false after we exit the loop");
//    }
//    */
//}
