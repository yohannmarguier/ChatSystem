//package fr.insa.chatsystem.net.transport.message;
//
//
//import org.json.JSONObject;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Nested;
//import org.junit.jupiter.api.Test;
//
//import java.net.InetAddress;
//import java.util.Map;
//
//import static org.junit.jupiter.api.Assertions.*;
//
///**
// * Black-box tests for DatagramMsg:
// * - only use public API (constructors, getters, JSON access)
// * - no assumptions about internal fields.
// */
//class DatagramMsgTest {
//
//    /**
//     * Simple test enum to avoid coupling tests to discovery enums.
//     */
//    private enum TestMsgType implements IMsgType {
//        PING, PONG;
//
//        @Override
//        public String getLabel() {
//            return "";
//        }
//    }
//
//    /**
//     * Minimal concrete subclass of DatagramMsg for testing purposes.
//     * We assume DatagramMsg is abstract.
//     */
//    private static class TestDatagramMsg extends DatagramMsg<TestMsgType> {
//
//        TestDatagramMsg(
//                TestMsgType type,
//                InetAddress targetAddress,
//                int targetPort,
//                InetAddress ownerAddress,
//                int ownerPort
//        ) {
//            super(type, targetAddress, targetPort, ownerAddress, ownerPort);
//        }
//    }
//
//    @Nested
//    @DisplayName("Valid construction")
//    class ValidConstruction {
//
//        @Test
//        @DisplayName("Constructor should expose values through getters")
//        void constructor_exposes_values_through_getters() throws Exception {
//            InetAddress target = InetAddress.getByName("192.0.2.10");
//            InetAddress owner = InetAddress.getByName("198.51.100.7");
//            TestMsgType type = TestMsgType.PING;
//            int targetPort = 4242;
//            int ownerPort = 4243;
//
//            DatagramMsg<TestMsgType> msg =
//                    new TestDatagramMsg(type, target, targetPort, owner, ownerPort);
//
//            assertEquals(type, msg.getType());
//            assertEquals(target, msg.getTargetAddress());
//            assertEquals(targetPort, msg.getTargetPort());
//            assertEquals(owner, msg.getOwnerAddress());
//            assertEquals(ownerPort, msg.getOwnerPort());
//        }
//
//        @Test
//        @DisplayName("JSON representation should be consistent with getters")
//        void json_representation_is_consistent_with_getters() throws Exception {
//            InetAddress target = InetAddress.getByName("192.0.2.10");
//            InetAddress owner = InetAddress.getByName("198.51.100.7");
//            TestMsgType type = TestMsgType.PING;
//            int targetPort = 4242;
//            int ownerPort = 4243;
//
//            DatagramMsg<TestMsgType> msg =
//                    new TestDatagramMsg(type, target, targetPort, owner, ownerPort);
//
//            // Hypothesis: getJson() returns a Map-like structure or JSONObject.
//            // Adapt the type and accessors to your actual implementation.
//            JSONObject json = msg.toJSON();
//
//            assertEquals(type.name(), json.get("type"));
//            assertEquals(target.getHostAddress(), json.get("targetAddress"));
//            assertEquals(targetPort, json.get("targetPort"));
//            assertEquals(owner.getHostAddress(), json.get("ownerAddress"));
//            assertEquals(ownerPort, json.get("ownerPort"));
//        }
//    }
//
//    @Nested
//    @DisplayName("Invalid inputs")
//    class InvalidInputs {
//
//        @Test
//        @DisplayName("Null type should be rejected")
//        void null_type_is_rejected() throws Exception {
//            InetAddress target = InetAddress.getByName("192.0.2.10");
//            InetAddress owner = InetAddress.getByName("198.51.100.7");
//
//            assertThrows(NullPointerException.class, () ->
//                    new TestDatagramMsg(null, target, 1234, owner, 5678)
//            );
//        }
//
//        @Test
//        @DisplayName("Null target address should be rejected")
//        void null_target_address_is_rejected() throws Exception {
//            InetAddress owner = InetAddress.getByName("198.51.100.7");
//
//            assertThrows(NullPointerException.class, () ->
//                    new TestDatagramMsg(TestMsgType.PING, null, 1234, owner, 5678)
//            );
//        }
//
//        @Test
//        @DisplayName("Null owner address should be rejected")
//        void null_owner_address_is_rejected() throws Exception {
//            InetAddress target = InetAddress.getByName("192.0.2.10");
//
//            assertThrows(NullPointerException.class, () ->
//                    new TestDatagramMsg(TestMsgType.PING, target, 1234, null, 5678)
//            );
//        }
//
//        @Test
//        @DisplayName("Negative target port should be rejected")
//        void negative_target_port_is_rejected() throws Exception {
//            InetAddress target = InetAddress.getByName("192.0.2.10");
//            InetAddress owner = InetAddress.getByName("198.51.100.7");
//
//            assertThrows(IllegalArgumentException.class, () ->
//                    new TestDatagramMsg(TestMsgType.PING, target, -1, owner, 5678)
//            );
//        }
//
//        @Test
//        @DisplayName("Port greater than 65535 should be rejected")
//        void too_large_port_is_rejected() throws Exception {
//            InetAddress target = InetAddress.getByName("192.0.2.10");
//            InetAddress owner = InetAddress.getByName("198.51.100.7");
//
//            assertThrows(IllegalArgumentException.class, () ->
//                    new TestDatagramMsg(TestMsgType.PING, target, 70000, owner, 5678)
//            );
//        }
//    }
//}
