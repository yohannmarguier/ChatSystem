package fr.insa.chatsystem.net.message;

public abstract class MsgFactory {

    public MsgFactory(){
    }

    public abstract NetMsg create();
}
