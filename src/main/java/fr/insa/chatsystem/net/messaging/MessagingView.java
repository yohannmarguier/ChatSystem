package fr.insa.chatsystem.net.messaging;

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
    public void onReaction(ReactionMsg msg) {
        System.out.println("New Reaction to message " + msg.getTargetMsgId()+": "+msg.getReaction());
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

