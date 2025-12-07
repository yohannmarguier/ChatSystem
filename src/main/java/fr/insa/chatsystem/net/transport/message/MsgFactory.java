package fr.insa.chatsystem.net.transport.message;

public abstract class MsgFactory {

    public MsgFactory(){
    }

    public abstract DatagramMsg create();
}
