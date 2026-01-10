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

    public static Reaction from(String emoji) {
        switch (emoji) {
            case "❤️" : return HEART;
            case "😂" : return LOL;
            case "👍" : return UP;
            case "👎" : return DOWN;
            case "😮" : return OMG;
            case "🥲" :  return SAD;
            default: return NONE;
        }
    }
}