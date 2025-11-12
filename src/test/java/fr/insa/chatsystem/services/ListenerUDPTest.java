package fr.insa.chatsystem.services;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.*;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ListenerUDP.
 * Focus areas:
 *  - lifecycle (start/stop, idempotency, double-start behavior)
 *  - port exposure and binding correctness
 *  - blocking receive, payload integrity, sender metadata
 *  - timeout receive behavior (SocketTimeoutException)
 *  - async_receive() currently being a no-op (doesn't throw or change state)
 *
 * Notes on flakiness avoidance:
 *  - We allocate a free UDP port via a helper (bind to 0, read the port, close) before creating the listener.
 *  - We use loopback (127.0.0.1) to keep traffic local and deterministic.
 */
class ListenerUDPTest {

    private ListenerUDP listenerUnderTest;

    @AfterEach
    void tearDown() {
        // Ensure the listener is stopped even if a test fails midway,
        // to release the UDP port and avoid leakage into other tests.
        if (listenerUnderTest != null && listenerUnderTest.isRunning()) {
            listenerUnderTest.stop();
        }
    }

    /* ------------------------- Helpers ------------------------- */

    /**
     * Reserves a free UDP port by binding to port 0, reading the actual port,
     * then closing the socket so the test can reuse that port immediately.
     */
    private static int reserveFreeUdpPort() throws SocketException {
        DatagramSocket tmp = new DatagramSocket(0, InetAddress.getLoopbackAddress());
        int p = tmp.getLocalPort();
        tmp.close();
        return p;
    }

    /**
     * Sends a single UDP datagram to (127.0.0.1, port) with the provided payload.
     * Uses an ephemeral sender socket to avoid port conflicts.
     */
    private static void sendUdp(int port, byte[] payload) throws IOException {
        try (DatagramSocket sender = new DatagramSocket(0, InetAddress.getLoopbackAddress())) {
            DatagramPacket pkt = new DatagramPacket(
                    payload,
                    payload.length,
                    InetAddress.getByName("127.0.0.1"),
                    port
            );
            sender.send(pkt);
        }
    }

    /* ------------------------- Tests ------------------------- */

    @Test
    void isRunning() throws IOException {
        int port = reserveFreeUdpPort();
        listenerUnderTest = new ListenerUDP(port);

        // Initially not running
        assertFalse(listenerUnderTest.isRunning(), "Listener should be stopped before start()");

        // After start(): running = true
        listenerUnderTest.start();
        assertTrue(listenerUnderTest.isRunning(), "Listener should be running after start()");

        // After stop(): running = false
        listenerUnderTest.stop();
        assertFalse(listenerUnderTest.isRunning(), "Listener should be stopped after stop()");

        // stop() should be idempotent (no exception, no state change)
        listenerUnderTest.stop();
        assertFalse(listenerUnderTest.isRunning(), "Listener should remain stopped after repeated stop()");
    }

    @Test
    void getPort() throws IOException {
        int port = reserveFreeUdpPort();
        listenerUnderTest = new ListenerUDP(port);

        // getPort returns the constructor port (not the socket's bound port, but they match here)
        assertEquals(port, listenerUnderTest.getPort(), "getPort() should reflect constructor value");

        listenerUnderTest.start();
        assertEquals(port, listenerUnderTest.getPort(), "getPort() should remain stable after start()");
    }

    @Test
    void start() throws IOException {
        int port = reserveFreeUdpPort();
        listenerUnderTest = new ListenerUDP(port);

        // First start works
        assertDoesNotThrow(listenerUnderTest::start, "First start() should bind the UDP port");

        // Starting again while already bound should fail with a bind-related exception
        // (the implementation tries to bind the same port again)
        assertThrows(SocketException.class, listenerUnderTest::start,
                "Second start() should fail because the port is already in use");

        // Still running after failed second start attempt
        assertTrue(listenerUnderTest.isRunning(), "Listener should remain running after failed second start()");
    }

    @Test
    void stop() throws IOException {
        int port = reserveFreeUdpPort();
        listenerUnderTest = new ListenerUDP(port);
        listenerUnderTest.start();
        assertTrue(listenerUnderTest.isRunning());

        listenerUnderTest.stop();
        assertFalse(listenerUnderTest.isRunning());

        // After stop, a receive() call must fail (socket is closed)
        assertThrows(SocketException.class, () -> listenerUnderTest.receive(),
                "receive() on a closed socket should throw SocketException");

        // Stopping again is safe
        assertDoesNotThrow(() -> listenerUnderTest.stop(), "stop() should be idempotent");
    }

    @Test
    void receive() throws Exception {
        int port = reserveFreeUdpPort();
        listenerUnderTest = new ListenerUDP(port);
        listenerUnderTest.start();

        // Prepare payload and send it first; UDP will buffer it until receive() is called.
        byte[] payload = "hello-udp".getBytes();
        sendUdp(port, payload);

        // Now perform a blocking receive
        DatagramPacket pkt = listenerUnderTest.receive();

        // Basic integrity checks
        assertNotNull(pkt, "Received packet must not be null");
        assertEquals(payload.length, pkt.getLength(), "Payload length must match");
        assertArrayEquals(payload, slice(pkt.getData(), pkt.getOffset(), pkt.getLength()),
                "Payload content must match exactly");

        // Sender metadata: address should be loopback (127.0.0.1)
        assertEquals(InetAddress.getLoopbackAddress(), pkt.getAddress(),
                "Sender must be loopback in this test scenario");
        assertTrue(pkt.getPort() > 0, "Sender port must be ephemeral (> 0)");

        // Listener remains running after a successful receive
        assertTrue(listenerUnderTest.isRunning(), "Listener should still be running after receive()");
    }

    @Test
    void receiveTimeOut() throws IOException {
        int port = reserveFreeUdpPort();
        listenerUnderTest = new ListenerUDP(port);
        listenerUnderTest.start();

        // No packet is sent; the call must time out
        assertThrows(SocketTimeoutException.class, () -> listenerUnderTest.receiveTimeOut(50),
                "receiveTimeOut() must throw when no packet arrives within the timeout");

        // After a timeout, the listener should still be usable: send one and receive it
        byte[] payload = "after-timeout".getBytes();
        sendUdp(port, payload);
        DatagramPacket pkt = listenerUnderTest.receive();
        assertEquals(payload.length, pkt.getLength(), "Listener should still receive after a timeout");
    }

    @Test
    void async_receive() throws IOException {
        int port = reserveFreeUdpPort();
        listenerUnderTest = new ListenerUDP(port);
        listenerUnderTest.start();

        // Current implementation is a no-op. We assert it does not throw and does not change state.
        assertDoesNotThrow(() -> listenerUnderTest.async_receive(), "async_receive() should be a safe no-op");
        assertTrue(listenerUnderTest.isRunning(), "async_receive() should not stop or alter the listener");

        // Subtle behavioral check: calling async_receive() must not consume queued data.
        // We enqueue one datagram, then call async_receive(), then perform a blocking receive() and expect the payload.
        byte[] payload = "async-noop".getBytes();
        sendUdp(port, payload);

        // Call the no-op method (should not affect buffering)
        listenerUnderTest.async_receive();

        DatagramPacket pkt = listenerUnderTest.receive();
        assertArrayEquals(payload, slice(pkt.getData(), pkt.getOffset(), pkt.getLength()),
                "async_receive() must not consume or alter buffered datagrams");
    }

    /* ------------------------- Small utility ------------------------- */

    /**
     * Returns a copy of the specified range of the array. Unlike Arrays.copyOfRange,
     * this avoids importing additional utilities and keeps tests self-contained.
     */
    private static byte[] slice(byte[] data, int offset, int len) {
        byte[] out = new byte[len];
        System.arraycopy(data, offset, out, 0, len);
        return out;
    }
}
