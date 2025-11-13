//package fr.insa.chatsystem.services;
//
//import org.junit.jupiter.api.AfterEach;
//import org.junit.jupiter.api.Test;
//
//import java.io.IOException;
//import java.net.*;
//import java.util.concurrent.*;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class SenderUDPTest {
//
//    private SenderUDP senderUnderTest;
//
//    @AfterEach
//    void tearDown() {
//        if (senderUnderTest != null) {
//            senderUnderTest.close();
//        }
//    }
//
//    /* ---------- Helpers ---------- */
//
//    // Reserve a free UDP port on loopback, then release it for reuse.
//    private static int reserveFreeUdpPort() throws SocketException {
//        DatagramSocket tmp = new DatagramSocket(0, InetAddress.getLoopbackAddress());
//        int p = tmp.getLocalPort();
//        tmp.close();
//        return p;
//    }
//
//    // Receiver task that binds early, signals readiness, then blocks on receive().
//    private static class UdpReceiver implements Callable<DatagramPacket> {
//        private final int port;
//        private final InetAddress bindAddr;
//        private final int timeoutMs;
//        private final CountDownLatch ready;
//
//        UdpReceiver(int port, InetAddress bindAddr, int timeoutMs, CountDownLatch ready) {
//            this.port = port;
//            this.bindAddr = bindAddr;
//            this.timeoutMs = timeoutMs;
//            this.ready = ready;
//        }
//
//        @Override
//        public DatagramPacket call() throws Exception {
//            byte[] buf = new byte[256];
//            try (DatagramSocket recv = new DatagramSocket(port, bindAddr)) {
//                // We are now bound and able to receive → wake up the sender side.
//                ready.countDown();
//                recv.setSoTimeout(timeoutMs);
//                DatagramPacket pkt = new DatagramPacket(buf, buf.length);
//                recv.receive(pkt);
//                return pkt;
//            }
//        }
//    }
//
//    private static byte[] slice(byte[] data, int offset, int len) {
//        byte[] out = new byte[len];
//        System.arraycopy(data, offset, out, 0, len);
//        return out;
//    }
//
//    /* ---------- Tests ---------- */
//
//    @Test
//    void sendMessage() throws Exception {
//        // Arrange: bind receiver FIRST and ensure it is actually blocking on receive()
//        int recvPort = reserveFreeUdpPort();
//        InetAddress loop = InetAddress.getByName("127.0.0.1");
//
//        CountDownLatch ready = new CountDownLatch(1);
//        ExecutorService pool = Executors.newSingleThreadExecutor();
//        Future<DatagramPacket> future = pool.submit(new UdpReceiver(recvPort, loop, 1500, ready));
//
//        // Wait until the receiver is bound and ready (avoid race: packet drop)
//        assertTrue(ready.await(500, TimeUnit.MILLISECONDS), "Receiver did not become ready in time");
//
//        // Act: open sender and send the datagram
//        senderUnderTest = new SenderUDP();
//        senderUnderTest.open();
//        String msg = "hello-unicast";
//        senderUnderTest.sendMessage(msg, loop, recvPort);
//
//        // Assert: receive should succeed because receiver was ready before send
//        DatagramPacket pkt;
//        try {
//            pkt = future.get(2, TimeUnit.SECONDS);
//        } finally {
//            pool.shutdownNow();
//        }
//
//        assertNotNull(pkt, "A datagram must be received");
//        assertArrayEquals(msg.getBytes(), slice(pkt.getData(), pkt.getOffset(), pkt.getLength()),
//                "Payload must match exactly");
//        assertEquals(loop, pkt.getAddress(), "Sender must be loopback in this test scenario");
//        assertTrue(pkt.getPort() > 0, "Sender port must be ephemeral (> 0)");
//    }
//
//    @Test
//    void broadcastMessage() throws Exception {
//        // WARNING: OS/network/CI may drop 255.255.255.255 → we chiefly assert 'no exception'.
//        // Still, we prepare a receiver BEFORE sending, best-effort verify delivery.
//        int bcastPort = reserveFreeUdpPort();
//
//        // Bind receiver on wildcard (any) rather than loopback — broadcast is not loopback traffic.
//        CountDownLatch ready = new CountDownLatch(1);
//        ExecutorService pool = Executors.newSingleThreadExecutor();
//        Future<DatagramPacket> future = pool.submit(
//                new UdpReceiver(bcastPort, new InetSocketAddress(0).getAddress(), 500, ready)
//                // new InetSocketAddress(0).getAddress() → INADDR_ANY (0.0.0.0)
//        );
//
//        assertTrue(ready.await(500, TimeUnit.MILLISECONDS), "Receiver did not become ready in time");
//
//        senderUnderTest = new SenderUDP(bcastPort);
//        senderUnderTest.open();
//
//        // Primary assertion: must not throw even if environment drops the broadcast
//        assertDoesNotThrow(() -> senderUnderTest.BroadcastMessage("hello-broadcast"),
//                "BroadcastMessage() should not throw");
//
//        boolean delivered = false;
//        try {
//            DatagramPacket pkt = future.get(1, TimeUnit.SECONDS);
//            String s = new String(pkt.getData(), pkt.getOffset(), pkt.getLength());
//            assertEquals("hello-broadcast", s, "Broadcast payload must match exactly");
//            delivered = true; // nice if it happens; not guaranteed
//        } catch (TimeoutException te) {
//            // Acceptable: broadcast often not looped back locally by the OS/network.
//        } finally {
//            pool.shutdownNow();
//        }
//
//        // Health-check: sender should still be usable after broadcast attempt
//        int recvPort = reserveFreeUdpPort();
//        CountDownLatch ready2 = new CountDownLatch(1);
//        ExecutorService pool2 = Executors.newSingleThreadExecutor();
//        Future<DatagramPacket> f2 = pool2.submit(new UdpReceiver(recvPort, InetAddress.getByName("127.0.0.1"), 1500, ready2));
//        assertTrue(ready2.await(500, TimeUnit.MILLISECONDS));
//        senderUnderTest.sendMessage("post-broadcast-health", InetAddress.getByName("127.0.0.1"), recvPort);
//        DatagramPacket pkt2 = f2.get(2, TimeUnit.SECONDS);
//        assertNotNull(pkt2, "Sender must remain usable after broadcast");
//        pool2.shutdownNow();
//
//        // Optional log (informational only)
//        // System.out.println("Broadcast delivered: " + delivered);
//    }
//
//    @Test
//    void open() throws Exception {
//        int anyPort = reserveFreeUdpPort();
//        senderUnderTest = new SenderUDP(anyPort);
//
//        // Before open → NPE because socket is null
//        assertThrows(NullPointerException.class, () ->
//                senderUnderTest.sendMessage("x", InetAddress.getByName("127.0.0.1"), anyPort), "It should be null before opening");
//
//        // open should succeed
//        assertDoesNotThrow(senderUnderTest::open);
//    }
//
//    @Test
//    void close() throws Exception {
//        int p = reserveFreeUdpPort();
//        senderUnderTest = new SenderUDP(p);
//        senderUnderTest.open();
//
//        // idempotent close
//        assertDoesNotThrow(senderUnderTest::close);
//        assertDoesNotThrow(senderUnderTest::close);
//
//        // After close, sending should fail at socket level
//        assertThrows(SocketException.class, () ->
//                senderUnderTest.sendMessage("x", InetAddress.getByName("127.0.0.1"), p));
//    }
//}
