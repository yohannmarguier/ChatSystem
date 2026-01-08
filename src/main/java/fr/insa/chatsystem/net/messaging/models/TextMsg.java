package fr.insa.chatsystem.net.messaging.models;

import fr.insa.chatsystem.net.messaging.MessagingContext;

import java.net.InetAddress;
import java.util.UUID;

/**
 * Chat message carrying plain text content.
 *
 * <p>Typical fields:</p>
 * <ul>
 *   <li>{@code content}: the text body</li>
 *   <li>{@code timestamp}: creation time (if not already provided by {@code NetMsg})</li>
 * </ul>
 */
public final class TextMsg extends ChatMsg {

    private final String content;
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
    public TextMsg(UUID owner, InetAddress targetAddress, int targetPort, InetAddress ownerAddress, int ownerPort, String content, int timeStamp) {
        super(owner, ChatMsgType.TEXT_MSG,targetAddress, targetPort, ownerAddress, ownerPort);
        this.content = content;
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

    public String getContent() {
        return content;
    }
}
