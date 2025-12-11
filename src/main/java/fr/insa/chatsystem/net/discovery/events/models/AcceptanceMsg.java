package fr.insa.chatsystem.net.discovery.events.models;

import fr.insa.chatsystem.net.discovery.core.DiscoveryContext;
import fr.insa.chatsystem.net.discovery.core.DiscoveryState;
import fr.insa.chatsystem.net.discovery.models.ContactList;
import fr.insa.chatsystem.net.discovery.events.NetworkMsgRegistry;
import fr.insa.chatsystem.net.discovery.events.NetworkMsgType;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Represents the NetworkMsg for accepting a connection request from a new user.
 */
public final class AcceptanceMsg extends NetworkMsg {

    /** contactList stores the Contacts in the Network to send it to the new user who has requested the connection. */
    private final JSONObject contactListJSON;
    /**
     * Instantiates the AcceptanceMsg.
     *
     * @param owner is the id of the user who has originally created the AcceptanceMsg.
     * @param targetAddress is the InetAddress of the target.
     * @param targetPort is the port on which the message will be sent.
     * @param ownerAddress is the InetAddress to join the owner of the message.
     * @param ownerPort is the port to join the owner of the message.
     */
    public AcceptanceMsg(int owner, InetAddress targetAddress, int targetPort, InetAddress ownerAddress, int ownerPort){
        super(owner, NetworkMsgType.ACCEPT_CONNECTION, targetAddress, targetPort, ownerAddress, ownerPort);
        this.contactListJSON = ContactList.getInstance().toJSON();
        fillJson();
    }

    private AcceptanceMsg(int owner, JSONObject contactListJSON, InetAddress targetAddress, int targetPort, InetAddress ownerAddress, int ownerPort){
        super(owner, NetworkMsgType.ACCEPT_CONNECTION, targetAddress, targetPort, ownerAddress, ownerPort);
        this.contactListJSON = contactListJSON;
        fillJson();
    }

    /**
     * Returns the contactList shared by the AcceptanceMsg.
     *
     * @return the contactList shared by the message.
     */
    public JSONObject getContactList(){
        return contactListJSON;
    }

    @Override
    protected void fillJson() {
        json.put("contactList", contactListJSON);
    }

    /**
     * Copies the received ContactList in those of the DiscoveryContext. Then the client become 'connected' in the
     * DiscoveryContext.
     *
     * @param cxt is the context of the NetworkDiscovery package. It provides the elements the message command
     *            requires.
     */
    @Override
    public void handle(DiscoveryContext cxt) {
        if(cxt.getDiscoveryState() == DiscoveryState.WAITING_CONNECTION_RESPONSE){
            System.out.println("[---PEERS--] Connection accepted by "+getOwnerAddress().getHostAddress());
            ContactList.getInstance().copyFromJSON(getContactList());
            cxt.setDiscoveryState(DiscoveryState.ACCEPTANCE_RECEIVED);
            cxt.getEventManager().notify(this);
        }
    }

    /*--------------------------------------JSON-Factory-----------------------------------------*/

    /* Adds the Class constructor to the NetworkMsgType */
    static {
        NetworkMsgRegistry.register(NetworkMsgType.ACCEPT_CONNECTION, DisconnectionMsg::fromJSON);
    }

    /**
     * Returns an AcceptanceMsg
     * @param json
     * @return
     */
    public static AcceptanceMsg fromJSON(JSONObject json){
        try {
            if(!json.getString("type").equals(NetworkMsgType.ACCEPT_CONNECTION.getLabel())){
                // the json do not correspond to a ConnectionMsg
                throw new IllegalArgumentException("Invalid JSON : the json type do not match with AcceptanceMsg");
            }
            int owner = json.getInt("owner");
            JSONObject contactListJSON = json.getJSONObject("contactList");
            String targetAddress = json.getString("targetAddress");
            int targetPort = json.getInt("targetPort");
            String ownerAddress = json.getString("ownerAddress");
            int ownerPort = json.getInt("ownerPort");
            try{
                return new AcceptanceMsg(owner, contactListJSON,InetAddress.getByName(targetAddress), targetPort, InetAddress.getByName(ownerAddress), ownerPort);
            }catch (UnknownHostException e){
                throw new IllegalArgumentException("Invalid JSON : An address in the JSON is not recognize : "+ e.getMessage());
            }
        }catch (JSONException e){
            throw new IllegalArgumentException("Invalid JSON attributes: "+e.getMessage());
        }
    }
}
