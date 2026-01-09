package fr.insa.chatsystem.db.models;

import java.time.LocalDateTime;
import java.util.Objects;

public class Message {

    private final long id;
    private final String content;
    private final LocalDateTime timestamp;
    private final Direction direction;
    private Reaction reaction;

    public Message(long id, String content, LocalDateTime timestamp, Direction direction) {
        this.id = id;
        this.content = content;
        this.timestamp = timestamp;
        this.direction = direction;
        this.reaction = Reaction.NONE;
    }

    public Message(String content, LocalDateTime timestamp, Direction direction) {
        this(-1L, content, timestamp, direction);
    }

    public long getId() {
        return id;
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

    public Reaction getReaction() {
        return reaction;
    }

    public void setReaction(Reaction reaction) {
        this.reaction = Objects.requireNonNull(reaction, "reaction");
    }
}
