package fr.insa.chatsystem.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class SQLiteDatabase {

    private static final String DB_URL = "jdbc:sqlite:chat.db";
    private final Connection connection;

    public SQLiteDatabase() throws SQLException {
        this.connection = DriverManager.getConnection(DB_URL);
        initSchema();
    }

    private void initSchema() throws SQLException {
        try (Statement st = connection.createStatement()) {

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS chatroom (
                    id         INTEGER PRIMARY KEY AUTOINCREMENT,
                    name       TEXT
                );
                """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS message (
                    id           INTEGER PRIMARY KEY AUTOINCREMENT,
                    chatroom_id  INTEGER NOT NULL,
                    sender       TEXT NOT NULL,
                    content      TEXT NOT NULL,
                    timestamp    TEXT NOT NULL,
                    direction    TEXT NOT NULL,
                    FOREIGN KEY(chatroom_id) REFERENCES chatroom(id)
                );
                """);

            st.executeUpdate("""
            CREATE TABLE IF NOT EXISTS contact (
                id           INTEGER PRIMARY KEY AUTOINCREMENT,
                username     TEXT NOT NULL,
            );
            """);
        }
    }

    public Connection getConnection() {
        return connection;
    }

}
