package fr.insa.chatsystem.models;

import java.net.DatagramSocket;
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

    public void copyList(HashMap<String, User> connectedUsersList){
        if(instance == null){
            instance = new ContactList(connectedUsersList);
        }
        this.connectedUsersList = connectedUsersList;
        this.nbConnectedUsers = connectedUsersList.size();
    }

    boolean addUser(int id, String pseudo, DatagramSocket socket){
        if(this.connectedUsersList.containsKey(pseudo)) {
            return false;
        }
        this.connectedUsersList.put(pseudo, new User(id, pseudo, socket));
        return true;
    }

    void removeUser(String pseudo){
        this.connectedUsersList.remove(pseudo);
    }
}
