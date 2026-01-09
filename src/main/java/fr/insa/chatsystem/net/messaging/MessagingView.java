package fr.insa.chatsystem.net.messaging;

import fr.insa.chatsystem.net.messaging.events.MessagingListener;
import fr.insa.chatsystem.net.messaging.models.ImageMsg;
import fr.insa.chatsystem.net.messaging.models.ReactionMsg;
import fr.insa.chatsystem.net.messaging.models.TextMsg;
import fr.insa.chatsystem.db.models.Reaction;

import java.util.UUID;

public class MessagingView implements MessagingListener {

    private MessagingView(){}

    public static void initialize(MessagingContext cxt){
        MessagingView v = new MessagingView();
        cxt.getEventManager().subscribe(v);
    }

    @Override
    public void onReaction(ReactionMsg msg) {
        // Reaction details are logged in onReactionReceived.
    }

    @Override
    public void onReactionReceived(UUID senderId, long messageId, Reaction reaction) {
        System.out.println("Reaction received from " + senderId + " on message " + messageId + ": " + reaction);
    }

    @Override
    public void onImageReceived(ImageMsg msg) {
        System.out.println("New Image received, its blob is: " + msg.getBlob().toString());
    }

    @Override
    public void onTextMessageReceived(TextMsg msg) {
        System.out.println("New Text Message received: " + msg.getContent());
    }
}
