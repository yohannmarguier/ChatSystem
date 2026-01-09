package fr.insa.chatsystem.db;

import fr.insa.chatsystem.models.Contact;
import fr.insa.chatsystem.models.Message;
import fr.insa.chatsystem.models.Direction;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MessageRepository {

    private final SQLiteDatabase database;

    public MessageRepository(SQLiteDatabase database) {
        this.database = database;
    }

    /**
     * Save a message for a given contact.
     */
    public void saveMessage(Contact contact, String content, Direction direction) {
        saveMessage(contact, content, direction, LocalDateTime.now());
    }

    /**
     * Save a message using an explicit timestamp (useful to keep in-memory and persisted copies aligned).
     */
    public void saveMessage(Contact contact, String content, Direction direction, LocalDateTime timestamp) {
        String sql = """
            INSERT INTO message (contact_id, content, timestamp, direction)
            VALUES (?, ?, ?, ?)
        """;

        try (PreparedStatement ps = database.getConnection().prepareStatement(sql)) {
            ps.setInt(1, getContactDbId(contact));
            ps.setString(2, content);
            ps.setString(3, timestamp.toString());
            ps.setString(4, direction.name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save message", e);
        }
    }

    /**
     * Load all messages exchanged with a given contact.
     */
    public List<Message> findMessagesByContact(Contact contact) {
        String sql = """
            SELECT content, timestamp, direction
            FROM message
            WHERE contact_id = ?
            ORDER BY id ASC
        """;

        List<Message> messages = new ArrayList<>();

        try (PreparedStatement ps = database.getConnection().prepareStatement(sql)) {
            ps.setInt(1, getContactDbId(contact));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    messages.add(new Message(
                        rs.getString("content"),
                        LocalDateTime.parse(rs.getString("timestamp")),
                        Direction.valueOf(rs.getString("direction"))
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load messages", e);
        }

        return messages;
    }

    public List<Message> findMessagesByUUID(UUID contactID) {
        String sql = """
        SELECT content, timestamp, direction
        FROM message
        WHERE contact_id = ?
        ORDER BY id ASC
    """;

        List<Message> messages = new ArrayList<>();

        try (PreparedStatement ps = database.getConnection().prepareStatement(sql)) {
            ps.setString(1, contactID.toString());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    messages.add(new Message(
                            rs.getString("content"),
                            LocalDateTime.parse(rs.getString("timestamp")),
                            Direction.valueOf(rs.getString("direction"))
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load messages", e);
        }

        return messages;
    }

    public Message getLastMessageFrom(Contact contact){
        return findMessagesByContact(contact).getLast();
    }

    /**
     * Resolve SQLite contact.id from logical user_id.
     */
    private int getContactDbId(Contact contact) throws SQLException {
        String sql = "SELECT id FROM contact WHERE user_id = ?";

        try (PreparedStatement ps = database.getConnection().prepareStatement(sql)) {
            ps.setString(1, contact.getUserId().toString());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }

        throw new IllegalStateException(
            "Contact not found in database: " + contact.getUserId()
        );
    }
}
