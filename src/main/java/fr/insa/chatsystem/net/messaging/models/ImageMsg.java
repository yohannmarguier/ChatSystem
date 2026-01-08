package fr.insa.chatsystem.net.messaging.models;

import fr.insa.chatsystem.net.messaging.MessagingContext;

import java.net.InetAddress;
import java.util.UUID;

/**
 * Chat message carrying an image payload.
 *
 * <p>Be explicit about representation:</p>
 * <ul>
 *   <li>byte[] payload for small images (beware size).</li>
 *   <li>timestamp of the creation of the message.</li>
 * </ul>
 */
public final class ImageMsg extends ChatMsg {

    private final byte[] blob;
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
    public ImageMsg(UUID owner, InetAddress targetAddress, int targetPort, InetAddress ownerAddress, int ownerPort, byte[] blob, int timeStamp) {
        super(owner,ChatMsgType.IMAGE_MSG, targetAddress, targetPort, ownerAddress, ownerPort);
        this.blob = blob;
        this.timeStamp = timeStamp;
    }

    @Override
    protected void updateJSON() {

    }

    @Override
    public void handle(MessagingContext cxt) {
        cxt.getEventManager().notify(this);
    }

    public byte[] getBlob() {
        return blob;
    }

    public int getTimeStamp() {
        return timeStamp;
    }
}
