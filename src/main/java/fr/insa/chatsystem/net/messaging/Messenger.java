package fr.insa.chatsystem.net.messaging;

import fr.insa.chatsystem.net.discovery.models.User;

/**
 * This class provides the facade for sending message to users using TCP protocol.
 */
public class Messenger {

    public Messenger(){

    }

    public boolean sendMessage(String string){
        return false;
    }

    public boolean reactToMsg(int msgId, String reaction){
        return false;
    }

    public boolean sendImage(String image){
        return false;
    }
}
