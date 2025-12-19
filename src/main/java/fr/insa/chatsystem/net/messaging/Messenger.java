package fr.insa.chatsystem.net.messaging;

import fr.insa.chatsystem.net.discovery.events.NetworkListener;

import java.util.Objects;

/**
 * Facade of the Messaging layer.
 *
 * <p>This class exposes a small, user-oriented API to send chat interactions
 * (text messages, images, reactions) while hiding all transport details
 * (TCP sessions, framing, retries, serialization, etc.).</p>
 *
 * <p>Design intent:</p>
 * <ul>
 *   <li>{@code Messenger} builds domain messages (e.g. {@code TextMsg})</li>
 *   <li>delegates actual IO to services living in {@code MessagingContext}</li>
 *   <li>and returns whether the request was accepted for sending.</li>
 * </ul>
 *
 * <p>Important: a {@code true} return value should mean "queued/accepted",
 * not necessarily "delivered", unless you implement explicit acknowledgements.</p>
 */
public class Messenger {

    /** Context providing transport/session services and dependencies for messaging. */
    private final MessagingContext cxt;

    /**
     * Creates a new messenger facade.
     *
     * @param cxt messaging context (must not be null)
     */
    public Messenger(MessagingContext cxt) {
        this.cxt = java.util.Objects.requireNonNull(cxt, "cxt");
    }

    /**
     * Sends a plain text message to a user.
     *
     * @param targetUserId recipient user id
     * @param text message content
     * @return true if the message was accepted for sending, false otherwise
     * @throws NullPointerException if text is null
     */
    public boolean sendMessage(int targetUserId, String text) {
        java.util.Objects.requireNonNull(text, "text");
        return false;
    }

    /**
     * Sends a reaction to an existing message.
     *
     * @param targetUserId recipient user id (owner of the conversation / peer)
     * @param msgId id of the message being reacted to
     * @param reaction reaction payload (emoji, short code, etc.)
     * @return true if accepted for sending, false otherwise
     * @throws NullPointerException if reaction is null
     */
    public boolean reactToMsg(int targetUserId, int msgId, String reaction) {
        java.util.Objects.requireNonNull(reaction, "reaction");
        return false;
    }

    /**
     * Sends an image message.
     *
     * <p>Do not use {@code String} for raw image bytes. Prefer:</p>
     * <ul>
     *   <li>a {@code byte[]} payload (small images only), or</li>
     *   <li>a {@code mediaId} referencing an uploaded blob, or</li>
     *   <li>a chunked transfer handled by the transport layer.</li>
     * </ul>
     *
     * @param targetUserId recipient user id
     * @param image image payload reference (encoding must be defined by your protocol)
     * @return true if accepted for sending, false otherwise
     * @throws NullPointerException if image is null
     */
    public boolean sendImage(int targetUserId, byte[] image) {
        java.util.Objects.requireNonNull(image, "image");
        return false;
    }

    /**
     * Subscribes a listener to messaging events.
     *
     * <p>The given {@link MessagingListener} will be notified by the underlying event manager
     * whenever the messaging module emits an event (e.g., text message received, imaged received,
     * received).</p>
     *
     * @param listener the listener to register (must not be null)
     * @throws NullPointerException if {@code listener} is null
     */
    public void subscribe(MessagingListener listener) {
        Objects.requireNonNull(listener, "listener");
        cxt.getEventManager().subscribe(listener);
    }

    /**
     * Unsubscribes a listener from messaging events.
     *
     * <p>After this call, the listener will no longer receive notifications from the messaging module.</p>
     *
     * @param listener the listener to unregister (must not be null)
     * @throws NullPointerException if {@code listener} is null
     */
    public void unsubscribe(MessagingListener listener) {
        Objects.requireNonNull(listener, "listener");
        cxt.getEventManager().unsubscribe(listener);
    }
}
