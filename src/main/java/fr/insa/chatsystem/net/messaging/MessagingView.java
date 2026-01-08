package fr.insa.chatsystem.net.messaging;

import fr.insa.chatsystem.net.messaging.events.MessagingListener;

public class MessagingView implements MessagingListener {

    @Override
    void onTextMessageReceived(TextMsg msg){
        System.out.println("New text message received: " + msg.ge);
    }
}

