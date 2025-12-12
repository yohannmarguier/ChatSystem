package fr.insa.chatsystem.net.discovery.models;

import fr.insa.chatsystem.net.JSONSerializable;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class User implements JSONSerializable {

    public enum Type{
        host,
        peer;
    }

    private int nID; // ensure user uniqueness over time, regardless of program executions
    public String userPseudo; // the public pseudonym of the user in the network

    public final Type type;

    protected InetAddress address; // the InetAddress of the user
    protected int port; // the port through which one can communicate with the user

    /*-------------------------------------Constructors------------------------------------------------*/

    private User(Type type){
        this.type = type;
    };

    /**
     * Instantiates a new User which can be the HostUser, the User which stores the information about
     * the user which has starts the program, or it can be a PeerUser, which stores the information about
     * another user connected to the network.
     *
     * @param id the identifier ensuring user uniqueness over time, regardless of program executions
     * @param pseudo the public pseudonym of the user in the network
     * @param type is the type of User to instantiate, a Type.host for the user of The machine running the program
     *             and a Type.peer for the remote users (peers)
     * @param address the InetAddress of the user
     * @param port the port through which one can communicate with the user
     */
    public User(int id, String pseudo, Type type, InetAddress address, int port){
        this.nID = id;
        this.userPseudo = pseudo;
        this.type = type;

        this.address = address;
        this.port = port;
    }

    /*----------------------------------------------Methods------------------------------------------------------*/


    public static User createFromJSON(JSONObject json) throws JSONException {
        User user = new User(Type.peer);
        user.copyFromJSON(json);
        return user;
    }

    /**
     * Modifies the pseudonym of the user;
     *
     * @param pseudo
     */
    public void setPseudo(String pseudo){
        userPseudo = pseudo;
    }

    /**
     * Returns nID, the identifier ensuring user uniqueness over time, regardless of program executions.
     */
    public int getID(){
        return this.nID;
    }

    /**
     * Returns the pseudonym of the User.
     *
     * @return userPseudo
     */
    public String getPseudo(){
        return userPseudo;
    }

    /**
     * Return if the user is the host or a peer.
     *
     * @return the type of the user.
     */
    public Type getType() {
        return type;
    }

    /**
     * Returns the port to join the user.
     *
     * @return the user port.
     */
    public int getPort() {
        return port;
    }

    /**
     * Returns the address to join the user.
     *
     * @return the InetAddress of the user.
     */
    public InetAddress getAddress(){
        return address;
    }

    /**
     * Returns a string which represent the instance of User, according to the convention :
     * [&id=nID&pseudo=userPseudo&address=address&port=port]
     * it does not contain the type of the user.
     *
     * @return a string representing the instance of User
     */
    @Override
    public String toString() {
        return "[&id=" + nID + "&pseudo=" + userPseudo + "&address=" + address.getHostAddress() + "&port=" + port + "]";
    }

    /*-------------------------------------JSONSerializable-Methods-----------------------------*/

    @Override
    public JSONObject toJSON() {
        JSONObject json = new JSONObject();
        json.put("id",this.nID);
        json.put("pseudo",userPseudo);
        json.put("ownerAddress",address.getHostAddress());
        json.put("ownerPort",port);
        return json;
    }

    @Override
    public String toJSONString() {
        return toJSON().toString();
    }

    public void copyFromJSON(JSONObject json) throws JSONException {
        this.nID = json.getInt("id");
        this.userPseudo = json.getString("pseudo");
        this.port = json.getInt("ownerPort");
        try{
            this.address = InetAddress.getByName(json.getString("ownerAddress"));
        }catch(UnknownHostException e){
            throw new JSONException("Unknown host: " + e.getMessage());
        }
    }
}
