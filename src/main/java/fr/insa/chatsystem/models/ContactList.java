package fr.insa.chatsystem.models;

import java.io.IOException;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.spi.InetAddressResolver;
import java.util.HashMap;

public class ContactList {

    private static ContactList instance;

    private HashMap<String, User> connectedUsersList;
    private int nbConnectedUsers;

    private ContactList(){
        this.nbConnectedUsers = 0;
        this.connectedUsersList = new HashMap<>();
    }

    private ContactList(HashMap<String, User> connectedUsersList){
        this.connectedUsersList = connectedUsersList;
        this.nbConnectedUsers = connectedUsersList.size();
    }

    public static ContactList getInstance(){
        if(instance == null){
            instance = new ContactList();
        }
        return ContactList.instance;
    }

    public boolean addUser(int id, String pseudo, InetAddress address,int port){
        if(this.connectedUsersList.containsKey(pseudo)) {
            return false;
        }
        this.connectedUsersList.put(pseudo, new User(id, pseudo, address, port));
        return true;
    }

    void removeUser(String pseudo){
        this.connectedUsersList.remove(pseudo);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for(String key : this.connectedUsersList.keySet()){
            sb.append(key + ": " + this.connectedUsersList.get(key).toString() + "\n");
        }
        return sb.toString();
    }

    public boolean copyFromString(String s) {
        try{
            if(instance == null){
                instance = new ContactList(connectedUsersList);
                return true;
            }
            this.connectedUsersList = parseContactListString(s);
            this.nbConnectedUsers = connectedUsersList.size();
            return true;
        }catch(IllegalArgumentException e){
            System.out.println(e);
            return false;
        }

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

                User user = new User(id_num, pseudo, inet, Integer.parseInt(port));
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
