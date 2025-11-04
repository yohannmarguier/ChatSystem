package fr.insa.chatsystem.models;

import fr.insa.chatsystem.controllers.UserController;

import java.net.DatagramSocket;

public class User {

    private int userID;
    public String userPseudo;

    public User(int id, String pseudo, DatagramSocket socket){
        this.userID = id;
        this.userPseudo = pseudo;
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

    public void connect(UserController controller){
        controller.connectUser(this);
    }

}
