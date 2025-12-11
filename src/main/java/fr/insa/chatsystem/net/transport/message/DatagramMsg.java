package fr.insa.chatsystem.net.transport.message;

import fr.insa.chatsystem.net.JSONSerializable;
import org.json.JSONObject;

import java.net.DatagramPacket;
import java.net.InetAddress;

/**
 * Represents a Message store in a DatagramPacket
 *
 * @param <T> is a Enum that represents every type your message can take.
 */
public class DatagramMsg<T extends IMsgType> implements JSONSerializable{

    /* this is the network communication for the target user.
    *  if the targetAddress is null and the port is 0 then it means the packet is for broadcast.
    */
    protected final InetAddress targetAddress;
    protected final int targetPort;

    /* this is the network communication information for the owner user */
    protected final InetAddress ownerAddress;
    protected final int ownerPort;

    /** type is an instance of an Enum which implements IMsgType to represents every type a DatagramMsg can be */
    protected final T type;
    /** json is the representation of the DatagramMsg in the jsonFormat*/
    protected final JSONObject json;
    /** true is the message is for the broadcast else false */
    protected final boolean bBroacast;

    /*-----------------------------------------Constructors-----------------------------------*/

    /**
     * Instantiates a DatagramMsg with the correct type
     *
     * @param type is the IMsgType of the DatagramMsg
     * @param targetAddress is the InetAddress of the target.
     * @param targetPort is the port on which the message will be sent.
     * @param ownerAddress is the InetAddress to join the owner of the message.
     * @param ownerPort is the port to join the owner of the message.
     */
    public DatagramMsg(T type, InetAddress targetAddress, int targetPort, InetAddress ownerAddress, int ownerPort) {
        this.type = type;
        this.targetAddress = targetAddress;
        this.targetPort = targetPort;
        this.ownerAddress = ownerAddress;
        this.ownerPort = ownerPort;

        /* Fills the json with information */
        this.json = new JSONObject();
        json.put("type", type.getLabel());
        if(getTargetAddress() == null && getTargetPort() == 0){
            bBroacast = true;
        }else{
            bBroacast = false;
            json.put("targetAddress", targetAddress.getHostAddress());
            json.put("targetPort", ownerPort);
        }
        json.put("ownerAddress", ownerAddress.getHostAddress());
        json.put("ownerPort", ownerPort);
    }

    /*----------------------------------------Getters&Setters---------------------------------------*/

    /**
     * Returns the InetAddress of the target of the DatagramMsg
     *
     * @return the target InetAddress.
     */
    public InetAddress getTargetAddress () {
        return targetAddress;
    }

    /**
     * Returns the port of the target of the DatagramMsg
     *
     * @return the target port
     */
    public int getTargetPort() {
        return targetPort;
    }

    /**
     * Returns the Address to join the owner of the message.
     *
     * @return the InetAddress of the owner.
     */
    public InetAddress getOwnerAddress() {
        return ownerAddress;
    }

    /**
     * Return the port to join the owner of the message.
     *
     * @return the ownerPort.
     */
    public int getOwnerPort(){
        return ownerPort;
    }

    /**
     * Returns the type of the DatagramMsg
     *
     * @return the type of the DatagramMsg
     */
    public T getType () {
        return type;
    }

    @Override
    public JSONObject toJSON() {
        return json;
    }

    @Override
    public String toString() {
        return toJSONString();
    }

    /*-----------------------------------------METHODS-----------------------------------------------*/

}
