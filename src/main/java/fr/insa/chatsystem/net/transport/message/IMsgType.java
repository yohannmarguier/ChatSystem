package fr.insa.chatsystem.net.transport.message;

/**
 * Common interface for message type enumerations used by {@link DatagramMsg}.
 * <p>
 * Each message type must provide a label used in JSON representations.
 */
public interface IMsgType {

    /**
     * Returns the label associated with this message type.
     * <p>
     * This label is used when serializing the message type to JSON.
     *
     * @return non-null label string
     */
    String getLabel();
}
