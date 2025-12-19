package fr.insa.chatsystem.net.messaging;

/**
 * Runtime context for the Messaging layer.
 *
 * <p>This object groups the dependencies needed by messaging components:
 * transport/session manager, serializers, storage, UI dispatcher, etc.</p>
 *
 * <p>Keep it focused: the context should expose only what message handling and sending needs
 * to avoid becoming a "god object". Prefer small dedicated services.</p>
 */
public class MessagingContext {

    private final MessagingEventManager eventManager;

    /**
     * Creates a messaging context.
     *
     * <p>In practice, you will inject dependencies through the constructor.</p>
     */
    public MessagingContext(MessagingEventManager eventManager) {
        this.eventManager = eventManager;
    }

    public MessagingEventManager getEventManager() {
        return eventManager;
    }
}
