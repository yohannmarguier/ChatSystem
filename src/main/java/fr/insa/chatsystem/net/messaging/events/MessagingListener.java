package fr.insa.chatsystem.net.messaging.events;

import fr.insa.chatsystem.net.messaging.models.ImageMsg;
import fr.insa.chatsystem.net.messaging.models.ReactionMsg;
import fr.insa.chatsystem.net.messaging.models.TextMsg;
import fr.insa.chatsystem.db.models.Reaction;

import java.util.UUID;

/**
 * Observer interface for the Messaging layer.
 *
 * <p>Implementations are notified when a chat message has been received, decoded,
 * and validated (wire bytes -> JSON -> {@code ChatMsg} subclass).</p>
 *
 * <p>Rule: callbacks are fast-path. Avoid blocking operations inside these methods.
 * If you need heavy work (IO, DB, image decoding), offload it to another thread.</p>
 */
public interface MessagingListener {

    /**
     * Called when a text message is received.
     *
     * @param msg decoded message (never null)
     */
    void onTextMessageReceived(TextMsg msg);

    /**
     * Called when a reaction message is received.
     *
     * @param msg decoded message (never null)
     */
    void onReaction(ReactionMsg msg);

    /**
     * Called when a reaction message is received (typed payload).
     *
     * @param senderId message sender (never null)
     * @param messageId id of the message being reacted to
     * @param reaction reaction enum (never null)
     */
    void onReactionReceived(UUID senderId, long messageId, Reaction reaction);

    /**
     * Called when an image message is received.
     *
     * @param msg decoded message (never null)
     */
    void onImageReceived(ImageMsg msg);
}
