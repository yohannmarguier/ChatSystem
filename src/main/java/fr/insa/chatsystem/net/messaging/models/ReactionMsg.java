package fr.insa.chatsystem.net.messaging.models;

import fr.insa.chatsystem.net.messaging.MessagingContext;

import java.net.InetAddress;
import java.util.UUID;

/**
 * Chat message representing a reaction to a previously sent message.
 *
 * <p>Typical fields:</p>
 * <ul>
 *   <li>{@code targetMsgId}: id of the message being reacted to</li>
 *   <li>{@code reaction}: emoji or short code</li>
 *   <li>{@code timestamp}: reaction time</li>
 * </ul>
 */
public final class ReactionMsg extends ChatMsg {

    private final int targetMsgId;
    private final String reaction;
    private final int timeStamp;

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
    public ReactionMsg(UUID owner, InetAddress targetAddress, int targetPort, InetAddress ownerAddress, int ownerPort, int targetMsgId, String reaction, int timeStamp) {
        super(owner, ChatMsgType.REACTION_MSG, targetAddress, targetPort, ownerAddress, ownerPort);
        this.targetMsgId = targetMsgId;
        this.reaction = reaction;
        this.timeStamp = timeStamp;
    }

    @Override
    protected void updateJSON() {

    }

    @Override
    public void handle(MessagingContext cxt) {
        cxt.getEventManager().notify(this);
    }

    public int getTimeStamp() {
        return timeStamp;
    }

    public int getTargetMsgId() {
        return targetMsgId;
    }

    public String getReaction() {
        return reaction;
    }
}
