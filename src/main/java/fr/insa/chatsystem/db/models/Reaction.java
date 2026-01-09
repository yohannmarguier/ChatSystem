package fr.insa.chatsystem.db.models;

public enum Reaction {
    HEART("❤️"),
    LOL("😂"),
    UP("👍"),
    DOWN("👎"),
    OMG("😮"),
    SAD("🥲"),
    NONE("")
    ;

    private final String emoji;
    Reaction(String label) {
        this.emoji = label;
    }

    public String getEmoji() {
        return emoji;
    }
}