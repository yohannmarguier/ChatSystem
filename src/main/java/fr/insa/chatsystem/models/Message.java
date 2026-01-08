package fr.insa.chatsystem.models;

import java.time.LocalDateTime;

public class Message {

    private final String content;
    private final LocalDateTime timestamp;
    private final Direction direction;

    public Message(String content, LocalDateTime timestamp, Direction direction) {
        this.content = content;
        this.timestamp = timestamp;
        this.direction = direction;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public Direction getDirection() {
        return direction;
    }
}