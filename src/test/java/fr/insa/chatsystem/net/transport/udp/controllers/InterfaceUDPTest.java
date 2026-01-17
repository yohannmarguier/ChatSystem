//package fr.insa.chatsystem.net.transport.udp.controllers;
//
//// package fr.insa.chatsystem.net.transport.udp.controllers;
//
//import fr.insa.chatsystem.net.transport.message.DatagramMsg;
//import fr.insa.chatsystem.net.transport.message.IMsgType;
//
//import org.junit.jupiter.api.AfterEach;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.net.*;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//import java.util.concurrent.CountDownLatch;
//import java.util.concurrent.TimeUnit;
//
//import static org.junit.jupiter.api.Assertions.*;
//
///**
// * Unit tests for {@link InterfaceUDP}.
// *
// * These tests:
// * - Treat InterfaceUDP as a black-box high-level API.
// * - Use a concrete test subclass to observe callbacks through onMsgReceived.
// * - Use real UDP sockets on localhost (loopback), with ephemeral ports discovered at runtime.
// * - Avoid relying on internal implementation details (IOContext, ServerUDP, SenderUDP, etc.).
// */
//class InterfaceUDPTest {
//
//    /**
//     * Simple message type enum used for testing.
//     */
//    private enum TestMsgType implements IMsgType {
//        DUMMY;
//
//        @Override
//        public String getLabel() {
//            return "DUMMY";
//        }
//    }
//
//    /**
//     * Concrete implementation of InterfaceUDP for tests.
//     * It captures received packets through onMsgReceived.
//     */
//    private static class TestInterfaceUDP extends InterfaceUDP<TestMsgType> {
//
//        private final Object lock = new Object();
//        private CountDownLatch receivedLatch = new CountDownLatch(1);
//        private DatagramPacket lastReceivedPacket;
//
//        public TestInterfaceUDP(int port) {
//            super(port);
//        }
//
//        @Override
//        public void onMsgReceived(DatagramPacket msg) {
//            // Capture a clone of the packet to avoid future mutation issues
//            synchronized (lock) {
//                byte[] copy = new byte[msg.getLength()];
//                System.arraycopy(msg.getData(), msg.getOffset(), copy, 0, msg.getLength());
//                lastReceivedPacket = new DatagramPacket(copy, copy.length, msg.getAddress(), msg.getPort());
//                receivedLatch.countDown();
//            }
//        }
//
//        @Override
//        public void onMsgSent(DatagramPacket msg) {
//            // Not used in these tests, but required by the interface.
//        }
//
//        /**
//         * Waits until a packet is received or timeout expires.
//         *
//         * @param timeout timeout value
//         * @param unit    timeout unit
//         * @return true if a packet was received, false on timeout
//         * @throws InterruptedException if the waiting thread is interrupted
//         */
//        public boolean awaitPacket(long timeout, TimeUnit unit) throws InterruptedException {
//            return receivedLatch.await(timeout, unit);
//        }
//
//        /**
//         * Returns the last packet captured by onMsgReceived.
//         *
//         * @return last received packet, may be null if none received
//         */
//        public DatagramPacket getLastReceivedPacket() {
//            synchronized (lock) {
//                return lastReceivedPacket;
//            }
//        }
//
//        /**
//         * Resets the latch and the last packet, used between scenarios.
//         */
//        public void resetReceptionState(int expectedCount) {
//            synchronized (lock) {
//                receivedLatch = new CountDownLatch(expectedCount);
//                lastReceivedPacket = null;
//            }
//        }
//    }
//
//    private TestInterfaceUDP udpInterface;
//    private DatagramSocket externalSender;
//    private DatagramSocket externalReceiver;
//
//    private int listeningPort;
//
//    @BeforeEach
//    void setUp() throws Exception {
//        // Arrange: choose an ephemeral UDP port explicitly, so that we know it.
//        try (DatagramSocket tmp = new DatagramSocket(0)) {
//            listeningPort = tmp.getLocalPort();
//        }
//
//        // Create concrete InterfaceUDP bound to this port
//        udpInterface = new TestInterfaceUDP(listeningPort);
//
//        // External sender/receiver sockets will be created by each test if needed
//        externalSender = null;
//        externalReceiver = null;
//    }
//
//    @AfterEach
//    void tearDown() {
//        // Always stop the interface and close any external sockets
//        if (udpInterface != null) {
//            udpInterface.stop();
//        }
//        if (externalSender != null && !externalSender.isClosed()) {
//            externalSender.close();
//        }
//        if (externalReceiver != null && !externalReceiver.isClosed()) {
//            externalReceiver.close();
//        }
//    }
//
//    // ---------------------------------------------------------------------
//    // Helper methods
//    // ---------------------------------------------------------------------
//
//    /**
//     * Creates a DatagramMsg<TestMsgType> for a given target and owner.
//     */
//    private DatagramMsg<TestMsgType> createTestMessage(InetAddress targetAddress,
//                                                       int targetPort,
//                                                       InetAddress ownerAddress,
//                                                       int ownerPort) {
//        return new DatagramMsg<>(
//                TestMsgType.DUMMY,
//                targetAddress,
//                targetPort,
//                ownerAddress,
//                ownerPort
//        );
//    }
//
//    // ---------------------------------------------------------------------
//    // Tests for receiving behavior via onMsgReceived
//    // ---------------------------------------------------------------------
//
//    @Test
//    void start_shouldAllowReceivingPacketsAndTriggerOnMsgReceived() throws Exception {
//        // Arrange
//        udpInterface.resetReceptionState(1);
//        udpInterface.start();
//
//        externalSender = new DatagramSocket();
//        InetAddress localhost = InetAddress.getByName("127.0.0.1");
//        String payload = "hello-interface";
//        byte[] data = payload.getBytes();
//
//        DatagramPacket out = new DatagramPacket(
//                data,
//                data.length,
//                localhost,
//                listeningPort
//        );
//
//        // Act
//        externalSender.send(out);
//
//        // Wait for the callback to be triggered
//        boolean received = udpInterface.awaitPacket(1, TimeUnit.SECONDS);
//
//        // Assert
//        assertTrue(received,
//                "InterfaceUDP should trigger onMsgReceived when a packet arrives on its listening port");
//
//        DatagramPacket in = udpInterface.getLastReceivedPacket();
//        assertNotNull(in, "onMsgReceived should have captured a packet");
//
//        assertEquals(payload,
//                new String(in.getData(), 0, in.getLength()),
//                "Payload seen by InterfaceUDP should match what was sent by the external sender");
//
//        assertEquals(externalSender.getLocalPort(),
//                in.getPort(),
//                "Source port seen by InterfaceUDP should be the external sender's port");
//    }
//
//    @Test
//    void stop_shouldPreventFurtherReception() throws Exception {
//        // Arrange
//        udpInterface.resetReceptionState(2);
//        udpInterface.start();
//
//        externalSender = new DatagramSocket();
//        InetAddress localhost = InetAddress.getByName("127.0.0.1");
//
//        // Send first packet: we expect it to be received
//        byte[] data1 = "first".getBytes();
//        DatagramPacket out1 = new DatagramPacket(data1, data1.length, localhost, listeningPort);
//        externalSender.send(out1);
//        boolean firstReceived = udpInterface.awaitPacket(1, TimeUnit.SECONDS);
//
//        assertTrue(firstReceived, "First packet should be received before stopping the interface");
//
//        // Act: stop the interface, then send a second packet
//        udpInterface.stop();
//
//        byte[] data2 = "second".getBytes();
//        DatagramPacket out2 = new DatagramPacket(data2, data2.length, localhost, listeningPort);
//        externalSender.send(out2);
//
//        // We expect no further reception after stop()
//        boolean secondReceived = udpInterface.awaitPacket(300, TimeUnit.MILLISECONDS);
//
//        // Assert
//        assertFalse(secondReceived,
//                "After stop(), InterfaceUDP should no longer trigger onMsgReceived for new packets");
//    }
//
//    // ---------------------------------------------------------------------
//    // Tests for send() behavior (unicast)
//    // ---------------------------------------------------------------------
//
//    @Test
//    void send_afterStart_shouldTransmitDatagramToTarget() throws Exception {
//        // Arrange
//        udpInterface.start();
//
//        // External receiver listening on an ephemeral port
//        externalReceiver = new DatagramSocket(0);
//        int targetPort = externalReceiver.getLocalPort();
//        InetAddress localhost = InetAddress.getByName("127.0.0.1");
//
//        DatagramMsg<TestMsgType> msg = createTestMessage(
//                localhost,
//                targetPort,
//                localhost,
//                12345
//        );
//
//        String expectedPayload = msg.toJSONString();
//
//        // Act
//        boolean success = udpInterface.send(msg);
//
//        // Assert: send() should indicate success
//        assertTrue(success, "send() should return true when the message is successfully handed to the UDP layer");
//
//        // And the external receiver should see a packet with the correct payload
//        externalReceiver.setSoTimeout(500);
//        byte[] buffer = new byte[65535];
//        DatagramPacket in = new DatagramPacket(buffer, buffer.length);
//        externalReceiver.receive(in);
//
//        String receivedPayload = new String(in.getData(), 0, in.getLength());
//        assertEquals(expectedPayload,
//                receivedPayload,
//                "External receiver should see the JSON representation of the DatagramMsg as payload");
//    }
//
//    @Test
//    void send_withoutStart_shouldNotDeliverAndReturnFalseOrThrow() throws Exception {
//        // Arrange
//        externalReceiver = new DatagramSocket(0);
//        int targetPort = externalReceiver.getLocalPort();
//        InetAddress localhost = InetAddress.getByName("127.0.0.1");
//
//        DatagramMsg<TestMsgType> msg = createTestMessage(
//                localhost,
//                targetPort,
//                localhost,
//                12345
//        );
//
//        // Act
//        boolean returned;
//        try {
//            returned = udpInterface.send(msg);
//        } catch (Exception e) {
//            // If implementation chooses to throw instead of returning false, we still consider it valid.
//            returned = false;
//        }
//
//        // Assert
//        // In both cases (false or exception), no packet should arrive at the receiver.
//        assertFalse(returned,
//                "send() should not succeed when start() has not been called");
//        externalReceiver.setSoTimeout(200);
//        byte[] buffer = new byte[1024];
//        DatagramPacket in = new DatagramPacket(buffer, buffer.length);
//
//        assertThrows(SocketTimeoutException.class,
//                () -> externalReceiver.receive(in),
//                "No packet should be delivered if send() is invoked before start()");
//    }
//
//    // ---------------------------------------------------------------------
//    // Tests for broadcast() behavior (contract-level)
//    // ---------------------------------------------------------------------
//
//    @Test
//    void broadcast_withoutStart_shouldNotReportSuccess() throws Exception {
//        // Arrange
//        InetAddress localhost = InetAddress.getByName("127.0.0.1");
//        int arbitraryPort = 12345;
//
//        DatagramMsg<TestMsgType> msg = createTestMessage(
//                null,        // null targetAddress to express broadcast intent
//                arbitraryPort,
//                localhost,
//                9999
//        );
//
//        // Act
//        boolean returned;
//        try {
//            returned = udpInterface.broadcast(msg);
//        } catch (Exception e) {
//            // If broadcast chooses to throw, we treat it as a failure from the caller perspective.
//            returned = false;
//        }
//
//        // Assert
//        assertFalse(returned,
//                "broadcast() should not report success when called before start()");
//    }
//
//    @Test
//    void broadcast_afterStart_shouldAttemptToSendAndReportSuccessIfNoError() throws Exception {
//        // Arrange
//        udpInterface.start();
//        InetAddress localhost = InetAddress.getByName("127.0.0.1");
//        int arbitraryPort = 54321;
//
//        DatagramMsg<TestMsgType> msg = createTestMessage(
//                null, // broadcast
//                arbitraryPort,
//                localhost,
//                9999
//        );
//
//        // Act
//        boolean returned;
//        try {
//            returned = udpInterface.broadcast(msg);
//        } catch (Exception e) {
//            // If an I/O error occurs internally, broadcast() may return false or throw.
//            // For this test we accept that as failure.
//            returned = false;
//        }
//
//        // Assert
//        // We only assert that broadcast() is capable of attempting a send and reporting success
//        // when the UDP layer does not fail. We do NOT assert that any receiver gets it,
//        // as broadcast delivery is highly environment-dependent.
//        assertTrue(returned,
//                "broadcast() should report success after start() when no I/O error occurs");
//    }
//
//    public enum MsgT implements IMsgType{
//        TYPE
//        ;
//
//        @Override
//        public String getLabel() {
//            return "TYPE";
//        }
//    }
//
//    private static final int TEST_PORT = 1871;
//
//    @Test
//    void receiveTest() throws Exception {
//        List<String> testMessages = Arrays.asList("alice", "bob", "chloe", "multi\nline string", "éàç");
//
//        List<String> receivedMessages = new ArrayList<>();
//        InterfaceUDP udp = new InterfaceUDP(TEST_PORT) {
//            @Override
//            public void onMsgReceived(DatagramPacket msg) {
//                String message = new String(msg.getData(), 0, msg.getLength());
//                System.out.println("received: " + message);
//                receivedMessages.add(message);
//            }
//
//            @Override
//            public void onMsgSent(DatagramPacket msg) {
//
//            }
//        };
//        udp.start();
//
//        DatagramSocket socket = new DatagramSocket(TEST_PORT+1);
//        for (String msg : testMessages) {
//            byte[] buffer = msg.getBytes();
//            DatagramPacket packet = new DatagramPacket(buffer, buffer.length, InetAddress.getLoopbackAddress(), TEST_PORT);
//            socket.send(packet);
//        }
//
//        Thread.sleep(100);
//        System.out.println(receivedMessages);
//        assertEquals(testMessages.size(), receivedMessages.size());
//        assertEquals(testMessages, receivedMessages);
//    }
//}