package fr.insa.chatsystem.net.discovery.events.models;

import fr.insa.chatsystem.net.discovery.core.DiscoveryContext;
import fr.insa.chatsystem.net.discovery.events.NetworkMsgType;
import fr.insa.chatsystem.net.transport.message.DatagramMsg;
import fr.insa.chatsystem.net.transport.message.IMsgType;

import java.net.InetAddress;

/**
 * Represents the Messages of The NetworkDiscovery. It provides the interface to :
 *  -create a new Message and its action/command.
 *  -create a
 */
public abstract sealed class NetworkMsg extends DatagramMsg<NetworkMsgType> permits AcceptanceMsg, ConnectionInitMsg, DisconnectionMsg, InvalidPseudoMsg, PseudoRequestMsg, RejectionMsg, ValidPseudoMsg

{

    /**
     * owner indicates the id of the User who created and sent the NetworkMsg
     */
    protected int owner;

    /**
     * Instantiates a NetworkMsg owned by owner of type.
     *
     * @param owner is the id of the user who owns the message.
     * @param type is the NetworkMsgType of the message.
     * @param targetAddress is the InetAddress of the target.
     * @param targetPort is the port on which the message will be sent.
     * @param ownerAddress is the InetAddress to join the owner of the message.
     * @param ownerPort is the port to join the owner of the message.
     */
    public NetworkMsg(int owner, NetworkMsgType type, InetAddress targetAddress, int targetPort, InetAddress ownerAddress, int ownerPort) {
        super(type, targetAddress, targetPort, ownerAddress, ownerPort);
        this.owner = owner;
        json.put("owner", owner);
    }

    /*------------------------------GETTER&SETTERS--------------------------------*/

    /**
     * Returns the id of the User in the network who creates and potentially sent the NetworkMsg.
     *
     * @return the owner of the NetworkMsg.
     */
    public int getOwner() {
        return owner;
    }

    /*---------------------------------ABSTRACT-METHODS-------------------------------------------------*/

    protected abstract void fillJson();

    /**
     * Handles the message drawbacks when receiving it. Therefore, this methods must only call at the receiving of it.
     *
     * @param cxt is the context of the NetworkDiscovery package. It provides the elements the message command
     *            requires.
     */
    public abstract void handle(DiscoveryContext cxt);



}
