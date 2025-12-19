package fr.insa.chatsystem.net.messaging;

import fr.insa.chatsystem.net.messaging.models.ImageMsg;
import fr.insa.chatsystem.net.messaging.models.ReactionMsg;
import fr.insa.chatsystem.net.messaging.models.TextMsg;

public interface MessagingListener {

    /**
     * TextMsg contains :
     * - userId of the owner
     * - content
     * - time
     */
    void onTextMessageReceived(TextMsg msg);

    /**
     * Reaction msg contains :
     * - userId of the owner
     * - msgId the message which is concerned by the reaction
     * - time
     */
    void onReaction(ReactionMsg msg);

    /**
     * ImageMsg contains :
     * - userId of the owner
     * - content
     * - time
     */
    void onImageReceived(ImageMsg msg);
}