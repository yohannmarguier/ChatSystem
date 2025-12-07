package fr.insa.chatsystem.net.transport.udp;

public interface UDPListerner {

    /**
     * Handles when UDP service receive a message.
     */
    public void onMsgReceived(String msg);

    /**
     * Handles when UDP service send a message.
     */
    public void onMsgSent(String msg);

}
