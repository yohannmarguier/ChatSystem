package fr.insa.chatsystem.net.messaging.models;

import fr.insa.chatsystem.net.messaging.MessagingContext;

import java.net.InetAddress;

public final class ReactionMsg extends ChatMsg {
    /**
     * Instantiates a {@code DatagramMsg} with the given type and addressing information.
     *
     * @param owner is the unique integer the identifies the user owner (i.e. the creator) of the message.
     * @param targetAddress IP address of the target, or {@code null} for broadcast
     * @param targetPort    UDP port on which the message will be sent
     * @param ownerAddress  IP address of the owner/sender, must not be {@code null}
     * @param ownerPort     UDP port to reach the owner/sender
     * @throws IllegalArgumentException if {@code type} or {@code ownerAddress} is {@code null},
     *                                  or if {@code ownerPort} is out of valid range
     */
    public ReactionMsg(int owner, InetAddress targetAddress, int targetPort, InetAddress ownerAddress, int ownerPort) {
        super(owner, ChatMsgType.REACTION_MSG, targetAddress, targetPort, ownerAddress, ownerPort);
    }

    @Override
    protected void updateJSON() {

    }

    @Override
    public void handle(MessagingContext cxt) {

    }
}
