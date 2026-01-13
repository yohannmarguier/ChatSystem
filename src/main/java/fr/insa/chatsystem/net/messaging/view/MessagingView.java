package fr.insa.chatsystem.net.messaging.view;

import fr.insa.chatsystem.db.models.Reaction;
import fr.insa.chatsystem.net.messaging.api.MessagingContext;
import fr.insa.chatsystem.net.messaging.events.MessagingListener;
import fr.insa.chatsystem.net.messaging.models.ImageMsg;
import fr.insa.chatsystem.net.messaging.models.ReactionMsg;
import fr.insa.chatsystem.net.messaging.models.TextMsg;

public class MessagingView implements MessagingListener {

    private MessagingView(){}

    public static void initialize(MessagingContext cxt){
        MessagingView v = new MessagingView();
        cxt.getEventManager().subscribe(v);
    }

    @Override
    public void onReactionReceived(ReactionMsg msg) {
        // Reaction details are logged in onReactionReceived.
        System.out.println("[MESSENGER] Reaction received from " + msg.getOwner().toString() + " on message " + msg.getMsgId().toString() + ": " + msg.getReaction());
    }

    @Override
    public void onReactionSent(ReactionMsg msg) {

    }

    @Override
    public void onImageReceived(ImageMsg msg) {
        System.out.println("[MESSENGER] New Image received, its blob is: " + msg.getBlob().toString());
    }

    @Override
    public void onImageSent(ImageMsg msg) {

    }

    @Override
    public void onTextMessageReceived(TextMsg msg) {
        System.out.println("[MESSENGER] New Text Message received: " + msg.getContent());
    }

    @Override
    public void onTextMessageSent(TextMsg msg) {

    }
}
