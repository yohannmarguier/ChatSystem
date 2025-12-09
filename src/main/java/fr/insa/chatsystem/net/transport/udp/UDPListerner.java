package fr.insa.chatsystem.net.transport.udp;

import java.net.DatagramPacket;

public interface UDPListerner {

    /**
     * Handles when UDP service receive a message.
     */
    public void onMsgReceived(DatagramPacket msg);

    /**
     * Handles when UDP service send a message.
     */
    public void onMsgSent(DatagramPacket msg);

}
