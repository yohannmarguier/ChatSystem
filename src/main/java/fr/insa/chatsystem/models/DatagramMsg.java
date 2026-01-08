package fr.insa.chatsystem.models;

import org.json.JSONException;
import org.json.JSONObject;

import java.net.DatagramPacket;
import java.net.DatagramSocket;

public class DatagramMsg implements JSONSerializable {

    private final DatagramMsgType datagramMsgType;

    private int owner;
    private String pseudo;
    private ContactList contactList;
    private String message;

    private DatagramPacket packet;

    /*-----------------------------------------Constructors-----------------------------------*/

    public DatagramMsg(DatagramMsgType datagramMsgType, int owner){
        this.datagramMsgType = datagramMsgType;
    }

    /*----------------------------------------Getters&Setters---------------------------------------*/

    public DatagramMsgType getType(){
        return datagramMsgType;
    }

    public int getOwner(){
        return owner;
    }

    public void setOwner(int owner){
        this.owner = owner;
    }

    public String getPseudo(){
        return pseudo;
    }

    public void setPseudo(String pseudo){
        this.pseudo = pseudo;
    }

    public ContactList getContactList(){
        return contactList;
    }

    public void setContactList(ContactList contactList){
        this.contactList = contactList;
    }

    public String getMessage(){
        return message;
    }

    public void setMessage(String message){
        this.message = message;
    }

    public DatagramPacket getPacket(){
        return null;
    }

    /*-----------------------------------------JSON-METHODS---------------------------------------------*/

    @Override
    public JSONObject toJSON() {
        JSONObject json= new JSONObject();
        json.put("type", this.datagramMsgType.toString());
        json.put("owner", this.owner);

        switch(this.datagramMsgType){
            case INIT_CONNECTION:
                json.put("pseudo", this.pseudo);
                break;
            case ACCEPT_CONNECTION:
                json.put("contactList", this.contactList.toJSON());
                break;
            case REJECT_CONNECTION:
                // add REJECT CAUSE : PseudoAlreadyExist, TooManyUsers
                break;
            case INIT_DISCONNECTION:
                break;
            case REQUEST_PSEUDO:
                json.put("pseudo", this.pseudo);
            case VALID_PSEUDO:
                break;
        }
        return json;
    }

    @Override
    public void copyFromJSON(JSONObject json) throws JSONException {

    }

    public static DatagramMsg fromJSON(JSONObject json) throws JSONException {
        DatagramMsgType type = DatagramMsgType.fromJSON(json);
        int owner = json.getInt("owner");
        DatagramMsg datagramMsg = new DatagramMsg(type, owner);

        switch (type) {
            case INIT_CONNECTION:
                datagramMsg.setPseudo(json.getString("pseudo"));
                break;
            case ACCEPT_CONNECTION:
                datagramMsg.setContactList(ContactList.getInstance());
                break;
            case REJECT_CONNECTION:
                // add REJECT CAUSE : PseudoAlreadyExist, TooManyUsers
                break;
            case INIT_DISCONNECTION:
                break;
            case REQUEST_PSEUDO:
                break;
            case VALID_PSEUDO:
                break;
        }
        return datagramMsg;
    }

    /*-----------------------------------------OVERRIDE-----------------------------------------------*/

}
