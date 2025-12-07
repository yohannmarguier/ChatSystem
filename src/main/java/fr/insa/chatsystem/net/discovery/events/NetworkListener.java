package fr.insa.chatsystem.net.discovery.events;

import fr.insa.chatsystem.net.discovery.events.models.*;

import java.net.InetAddress;

/**
 * Provides the methods for being notified of the Network Event.
 */
public interface NetworkListener {

    /* /////////////////////////////////////////////////////////////////////////////////////////////////////////////////
     * ----------------------------------------------SERVER-SIDE--------------------------------------------------------
     * ///////////////////////////////////////////////////////////////////////////////////////////////////////////////*/

    /**
     * It is notified when the machine receives a connection request from a new user.
     *
     * @param msg is the message received;
     */
    void onConnectionRequest(ConnectionInitMsg msg);

    /**
     * It is notified when the machine receives a disconnection notification from a peer user.
     *
     * @param msg is the message received;
     */
    void onDisconnection(DisconnectionMsg msg);

    /**
     * It is notified when the machine receives a pseudo change request from a peer user.
     *
     * @param msg is the message received;
     */
    void onPseudoChangeRequest(PseudoRequestMsg msg);


    /* /////////////////////////////////////////////////////////////////////////////////////////////////////////////////
     * ----------------------------------------------CLIENT-SIDE--------------------------------------------------------
     * ///////////////////////////////////////////////////////////////////////////////////////////////////////////////*/

    /**
     * It is notified when the machine receives a positive response from the network for its connection request.
     *
     * @param msg is the message received;
     */
    void onConnectionAcceptance(AcceptanceMsg msg);

    /**
     * It is notified when the machine receives a negative response from the network for its connection request.
     *
     * @param msg is the message received;
     */
    void onConnectionRejection(RejectionMsg msg);

    /**
     * It is notified when the machine receives a positive response from the network for its pseudo change request.
     *
     * @param msg is the message received;
     */
    void onValidPseudo(ValidPseudoMsg msg);

    /**
     * It is notified when the machine receives a negative response from the network for its pseudo change request.
     *
     * @param msg is the message received;
     */
    void onInvalidPseudo(InvalidPseudoMsg msg);

}
