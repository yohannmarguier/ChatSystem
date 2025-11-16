//package fr.insa.chatsystem.models;
//
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.net.InetAddress;
//import java.net.UnknownHostException;
//
//import static org.junit.jupiter.api.Assertions.*;
//
///**
// * Unit tests for the ContactList class.
// * Tests include:
// *  - Singleton behavior (getInstance)
// *  - addUser and removeUser logic
// *  - String serialization (toString)
// *  - String parsing (copyFromString)
// *  - Size tracking
// */
//class ContactListTest {
//
//    @BeforeEach
//    void resetSingleton() {
//        // Resets the singleton before each test to avoid shared state between tests.
//        // Using copyFromString("") replaces the internal map with an empty one.
//        ContactList.getInstance().copyFromString("");
//    }
//
//    @Test
//    void getInstance() {
//        ContactList instance = ContactList.getInstance();
//        assertNotNull(instance);
//        assertEquals(0, instance.size());
//    }
//
//    @Test
//    void addUser() {
//        ContactList instance = ContactList.getInstance();
//
//        try {
//            // Add two distinct users
//            assertTrue(instance.addUser(1, "userTest1", InetAddress.getByName("127.0.0.1"), 7777));
//            assertEquals(1, instance.size());
//            assertTrue(instance.addUser(2, "userTest2", InetAddress.getByName("127.0.0.1"), 7778));
//            assertEquals(2, instance.size());
//
//            // Try adding a user with an existing pseudo -> should fail
//            assertFalse(instance.addUser(3, "userTest2", InetAddress.getByName("127.0.0.1"), 7779));
//            assertEquals(2, instance.size());
//
//            // Remove the user, then add again -> should succeed
//            instance.removeUser("userTest2");
//            assertTrue(instance.addUser(2, "userTest2", InetAddress.getByName("127.0.0.1"), 7778));
//            assertEquals(2, instance.size());
//        } catch (UnknownHostException e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    @Test
//    void removeUser() {
//        ContactList instance = ContactList.getInstance();
//
//        try {
//            instance.addUser(1, "userTest1", InetAddress.getByName("127.0.0.1"), 7777);
//            instance.addUser(2, "userTest2", InetAddress.getByName("127.0.0.1"), 7778);
//        } catch (UnknownHostException e) {
//            throw new RuntimeException(e);
//        }
//
//        assertEquals(2, instance.size());
//        instance.removeUser("userTest2");
//        assertEquals(1, instance.size());
//
//        // Removing a non-existent user should not throw or change the size
//        instance.removeUser("userTest2");
//        assertEquals(1, instance.size());
//
//        instance.removeUser("userTest1");
//        assertEquals(0, instance.size());
//    }
//
//    @Test
//    void testToString() {
//        ContactList instance = ContactList.getInstance();
//
//        try {
//            instance.addUser(10, "alice", InetAddress.getByName("127.0.0.1"), 9000);
//            instance.addUser(11, "bob", InetAddress.getByName("127.0.0.1"), 9001);
//        } catch (UnknownHostException e) {
//            throw new RuntimeException(e);
//        }
//
//        String s = instance.toString();
//        assertNotNull(s);
//        assertFalse(s.isBlank());
//
//        // Since HashMap iteration order is not guaranteed, we only check for markers
//        assertTrue(s.contains("alice"));
//        assertTrue(s.contains("bob"));
//        assertTrue(s.contains("id="));
//        assertTrue(s.contains("pseudo="));
//        assertTrue(s.contains("address="));
//        assertTrue(s.contains("port="));
//    }
//
//    @Test
//    void copyFromString_valid_singleUser_roundTrip() {
//        ContactList instance = ContactList.getInstance();
//
//        // Input format must match the parser expectations:
//        // "<key>: [id=...&pseudo=...&address=...&port=...]"
//        String in = "charlie: [id=42&pseudo=charlie&address=127.0.0.1&port=7777]\n";
//
//        assertTrue(instance.copyFromString(in));
//        assertEquals(1, instance.size());
//
//        // toString() output should contain equivalent information
//        String out = instance.toString();
//        System.out.println(out);
//        assertTrue(out.contains("charlie:"));
//        assertTrue(out.contains("id=42"));
//        assertTrue(out.contains("pseudo=charlie"));
//        assertTrue(out.contains("address=127.0.0.1"));
//        assertTrue(out.contains("port=7777"));
//    }
//
//    @Test
//    void copyFromString_valid_multiUser_orderAgnostic() {
//        ContactList instance = ContactList.getInstance();
//
//        String in =
//                """
//                        u1: [id=1&pseudo=u1&address=127.0.0.1&port=8001]
//                        u2: [id=2&pseudo=u2&address=127.0.0.1&port=8002]
//                        """;
//
//        assertTrue(instance.copyFromString(in));
//        assertEquals(2, instance.size());
//
//        String out = instance.toString();
//        // Again, we don’t assume ordering — just verify each expected entry exists
//        assertTrue(out.contains("u1:"));
//        assertTrue(out.contains("id=1"));
//        assertTrue(out.contains("port=8001"));
//
//        assertTrue(out.contains("u2:"));
//        assertTrue(out.contains("id=2"));
//        assertTrue(out.contains("port=8002"));
//    }
//
//    @Test
//    void copyFromString_invalid_keepsPreviousState() {
//        ContactList instance = ContactList.getInstance();
//
//        // Start with a valid state (1 user)
//        String valid =
//                "ok: [id=10&pseudo=ok&address=127.0.0.1&port=9000]\n";
//        assertTrue(instance.copyFromString(valid));
//        assertEquals(1, instance.size());
//
//        // Invalid string: port is not numeric
//        String invalid =
//                "bad: [id=11&pseudo=bad&address=127.0.0.1&port=NaN]\n";
//        assertFalse(instance.copyFromString(invalid));
//
//        // After failure, the previous state should remain unchanged
//        assertEquals(1, instance.size());
//        String out = instance.toString();
//        assertTrue(out.contains("ok:"));
//        assertFalse(out.contains("bad:"));
//    }
//
//    @Test
//    void size() {
//        ContactList instance = ContactList.getInstance();
//        assertEquals(0, instance.size());
//
//        try {
//            assertTrue(instance.addUser(1, "p1", InetAddress.getByName("127.0.0.1"), 7001));
//            assertEquals(1, instance.size());
//
//            assertTrue(instance.addUser(2, "p2", InetAddress.getByName("127.0.0.1"), 7002));
//            assertEquals(2, instance.size());
//
//            // Duplicate pseudo should not increase size
//            assertFalse(instance.addUser(3, "p2", InetAddress.getByName("127.0.0.1"), 7003));
//            assertEquals(2, instance.size());
//
//            instance.removeUser("p1");
//            assertEquals(1, instance.size());
//
//            instance.removeUser("p2");
//            assertEquals(0, instance.size());
//        } catch (UnknownHostException e) {
//            throw new RuntimeException(e);
//        }
//    }
//}
