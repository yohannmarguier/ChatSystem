package fr.insa.chatsystem.models;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.spi.InetAddressResolver;
import java.util.HashMap;

public class ContactList implements JSONSerializable{

    private static ContactList instance;

    private HashMap<String, User> connectedUsersList;

    private ContactList(){
        this.connectedUsersList = new HashMap<>();
    }

    private ContactList(HashMap<String, User> connectedUsersList){
        this.connectedUsersList = connectedUsersList;
    }

    public static ContactList getInstance(){
        if(instance == null){
            instance = new ContactList();
        }
        return ContactList.instance;
    }

    public int size(){
        return this.connectedUsersList.size();
    }

    public boolean isEmpty(){
        return this.connectedUsersList.isEmpty();
    }

    public boolean containsPseudo(Object key){
        return this.connectedUsersList.containsKey(key);
    }

    public boolean addUser(int id, String pseudo, InetAddress address,int port){
        if(this.connectedUsersList.containsKey(pseudo)) {
            return false;
        }
        this.connectedUsersList.put(pseudo, new User(id, pseudo, User.Type.peer, address, port));
        return true;
    }

    public boolean changePseudo(int id, String new_pseudo){
        User user = this.getUserFromID(id);
        if(user == null){
            return false;
        }
        String formerPseudo = user.getPseudo();
        if(formerPseudo.equals(new_pseudo)){
            return true;
        }
        this.removeUser(formerPseudo);
        user.setPseudo(new_pseudo);
        this.connectedUsersList.put(new_pseudo, user);
        return true;
    }

    public void removeUser(String pseudo){
        this.connectedUsersList.remove(pseudo);
    }

    public User getUserFromID(final int nId){
        for(String pseudo : this.connectedUsersList.keySet()) {
            User user = this.connectedUsersList.get(pseudo);
            if (user.getID() == nId)
                return user;
        }
        return null;
    }

    public void print(){
        System.out.println(this);
    }

    @Override
    public JSONObject toJSON() {
        JSONObject json = new JSONObject();
        for(String key : this.connectedUsersList.keySet()){
            json.put(key, this.connectedUsersList.get(key).toJSON());
        }
        return json;
    }

    @Override
    public void copyFromJSON(JSONObject json) throws JSONException {
        this.connectedUsersList = new HashMap<>();
        for(String key : json.keySet()){
            this.connectedUsersList.put(key, User.createFromJSON(json.getJSONObject(key)));
        }
    }

//    public static ContactList fromJSON(JSONObject json) throws JSONException {
//        ContactList contactList = getInstance();
//        contactList.connectedUsersList = new HashMap<>();
//        for(String key : json.keySet()){
//            contactList.connectedUsersList.put(key, User.createFromJSON(json));
//        }
//        return ContactList.getInstance();
//    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        int count = 1;
        for(String key : this.connectedUsersList.keySet()) {
            sb.append(key + ": " + this.connectedUsersList.get(key).toString());
            if(count < this.connectedUsersList.keySet().size()){
                sb.append("\n");
            }
            count++;
        }
        return sb.toString();
    }

    private static HashMap<String, User> parseContactListString(String contactListStr) throws IllegalArgumentException {
        HashMap<String, User> map = new HashMap<>();

        // split each line
        String[] lines = contactListStr.split("\\n");

        for (String line : lines) {
            if (line.isBlank()) continue;

            // split key from user info
            int sepIndex = line.indexOf(": ");
            if (sepIndex == -1) continue;

            String key = line.substring(0, sepIndex).trim();
            String userStr = line.substring(sepIndex + 2).trim(); // [id=...&...]

            // removes brackets
            userStr = userStr.substring(1, userStr.length() - 1);

            // extracts fields
            String[] parts = userStr.split("&");
            String id = null, pseudo = null, address = null, port = null;

            for (String part : parts) {
                String[] kv = part.split("=", 2);
                if (kv.length != 2) continue;
                switch (kv[0]) {
                    case "id" -> id = kv[1];
                    case "pseudo" -> pseudo = kv[1];
                    case "address" -> address = kv[1];
                    case "port" -> port = kv[1];
                }
            }

            // builds map
            try {
                int id_num = Integer.parseInt(id);
                int port_num = Integer.parseInt(port);
                InetAddress inet = InetAddress.getByName(address);

                User user = new User(id_num, pseudo, User.Type.peer, inet, Integer.parseInt(port));
                map.put(key, user);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid numeric value (id=" + id + ", port=" + port + ")", e);
            } catch (UnknownHostException e) {
                throw new IllegalArgumentException("Invalid address: " + address, e);
            }
        }
        return map;
    }
}
