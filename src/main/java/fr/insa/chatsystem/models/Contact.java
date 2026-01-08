package fr.insa.chatsystem.models;

public class Contact {
    private final String userId;
    private String username;

    public Contact(String userId, String username) {
        this.userId = userId;
        this.username = username;
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }
}
