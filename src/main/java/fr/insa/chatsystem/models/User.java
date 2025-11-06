package fr.insa.chatsystem.models;

import java.net.DatagramSocket;
import java.net.InetAddress;

public class User {

    private int userID;
    public String userPseudo;
    private InetAddress address;
    private int port;

    public User(int id, String pseudo, InetAddress address, int port){
        this.userID = id;
        this.userPseudo = pseudo;
        this.address = address;
        this.port = port;
    }

    public void setUserID(int id){
        userID = id;
    }

    public void setUserPseudo(String pseudo){
        userPseudo = pseudo;
    }

    public int getUserID(){
        return userID;
    }

    public String getUserPseudo(){
        return userPseudo;
    }

    @Override
    public String toString() {
        return "[&id=" + userID + "&pseudo=" + userPseudo + "&address=" + address + "&port=" + port + "]";
    }
}
