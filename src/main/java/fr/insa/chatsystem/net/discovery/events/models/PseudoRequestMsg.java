package fr.insa.chatsystem.net.discovery.events.models;

import fr.insa.chatsystem.net.discovery.core.DiscoveryContext;
import fr.insa.chatsystem.net.discovery.events.NetworkMsgRegistry;
import fr.insa.chatsystem.net.discovery.events.NetworkMsgType;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Represent the NetworkMsg for requesting a pseudo change.
 */
public final class PseudoRequestMsg extends NetworkMsg {

    /** pseudo is the request pseudo. */
    protected String requestedPseudo;

    /**
     * Instantiates the PseudoRequestMsg.
     * @param owner is the id of the user who has originally created the PseudoRequesting.
     * @param requestedPseudo is the pseudo requested by the owner.
     * @param targetAddress is the InetAddress of the target.
     * @param targetPort is the port on which the message will be sent.
     * @param ownerAddress is the InetAddress to join the owner of the message.
     * @param ownerPort is the port to join the owner of the message.
     */
    public PseudoRequestMsg(int owner, String requestedPseudo, InetAddress targetAddress, int targetPort, InetAddress ownerAddress, int ownerPort){
        super(owner, NetworkMsgType.REQUEST_PSEUDO, targetAddress, targetPort, ownerAddress, ownerPort);
        this.requestedPseudo =  requestedPseudo;
        fillJson();
    }

    /**
     * Returns the pseudo of the owner is requesting.
     *
     * @return the pseudo of the owner who is asking for.
     */
    public String getRequestedPseudo(){
        return requestedPseudo;
    }


    @Override
    protected void fillJson() {
        json.put("pseudo", requestedPseudo);
    }

    @Override
    public void handle(DiscoveryContext cxt) {

    }

    /*--------------------------------------JSON-Factory-----------------------------------------*/

    static {
        NetworkMsgRegistry.register(NetworkMsgType.REQUEST_PSEUDO, PseudoRequestMsg::fromJSON);
    }

    public static PseudoRequestMsg fromJSON(JSONObject json){
        try {
            if(!json.getString("type").equals(NetworkMsgType.REQUEST_PSEUDO.getLabel())){
                // the json do not correspond to a ConnectionMsg
                throw new IllegalArgumentException("Invalid JSON : the json type do not match with PseudoRequestMsg");
            }
            int owner = json.getInt("owner");
            String requestedPseudo = json.getString("pseudo");
            String targetAddress = json.getString("targetAddress");
            int targetPort = json.getInt("targetPort");
            String ownerAddress = json.getString("ownerAddress");
            int ownerPort = json.getInt("ownerPort");
            try{
                return new PseudoRequestMsg(owner, requestedPseudo, InetAddress.getByName(targetAddress), targetPort, InetAddress.getByName(ownerAddress), ownerPort);
            }catch (UnknownHostException e){
                throw new IllegalArgumentException("Invalid JSON : An address in the JSON is not recognize : "+ e.getMessage());
            }
        }catch (JSONException e){
            throw new IllegalArgumentException("Invalid JSON attributes: "+e.getMessage());
        }
    }
}
