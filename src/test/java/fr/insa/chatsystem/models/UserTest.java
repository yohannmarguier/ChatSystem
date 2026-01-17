//package fr.insa.chatsystem.models;
//
//import fr.insa.chatsystem.net.discovery.models.User;
//import org.junit.jupiter.api.Test;
//
//import java.net.InetAddress;
//import java.net.UnknownHostException;
//
//import static org.junit.jupiter.api.Assertions.*;
//
///**
// * Unit tests for the User class.
// * Tests the correctness of accessors, mutators, and toString() representation.
// */
//class UserTest {
//
//    @Test
//    void setUserPseudo() {
//        try {
//            // Create a User instance with an initial pseudo
//            User user = new User(1, "Alice", User.Type.PEER, InetAddress.getByName("127.0.0.1"), 8080);
//
//            // Verify the initial pseudo
//            assertEquals("Alice", user.getPseudo());
//
//            // Change the pseudo
//            user.setPseudo("Bob");
//
//            // Verify that the pseudo has been correctly updated
//            assertEquals("Bob", user.getPseudo());
//        } catch (UnknownHostException e) {
//            fail("Unexpected UnknownHostException: " + e.getMessage());
//        }
//    }
//
//    @Test
//    void getUserID() {
//        try {
//            // Create a User and verify that getUserID returns the constructor value
//            User user = new User(42, "Charlie", User.Type.HOST, InetAddress.getByName("localhost"), 9000);
//            assertEquals(42, user.getID());
//        } catch (UnknownHostException e) {
//            fail("Unexpected UnknownHostException: " + e.getMessage());
//        }
//    }
//
//    @Test
//    void getUserPseudo() {
//        try {
//            // Create a User with a known pseudo
//            User user = new User(2, "Diana", User.Type.PEER, InetAddress.getByName("localhost"), 7000);
//
//            // Verify that getUserPseudo() returns the correct value
//            assertEquals("Diana", user.getPseudo());
//        } catch (UnknownHostException e) {
//            fail("Unexpected UnknownHostException: " + e.getMessage());
//        }
//    }
//
//    @Test
//    void testToString() {
//        try {
//            // Create a user with deterministic address and port
//            InetAddress address = InetAddress.getByName("127.0.0.1");
//            User user = new User(99, "Eve", User.Type.PEER, address, 12345);
//
//            // Build expected string based on User.toString() format:
//            // "[&id=nID&pseudo=userPseudo&address=address&port=port]"
//            String expected = "[&id=99&pseudo=Eve&address=127.0.0.1&port=12345]";
//
//            // Check that toString returns exactly this format
//            assertEquals(expected, user.toString());
//
//            // Extra sanity checks for components
//            assertTrue(user.toString().contains("id=99"));
//            assertTrue(user.toString().contains("pseudo=Eve"));
//            assertTrue(user.toString().contains("address=127.0.0.1"));
//            assertTrue(user.toString().contains("port=12345"));
//        } catch (UnknownHostException e) {
//            fail("Unexpected UnknownHostException: " + e.getMessage());
//        }
//    }
//}
