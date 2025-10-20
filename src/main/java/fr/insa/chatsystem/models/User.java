package fr.insa.chatsystem.models;

import fr.insa.chatsystem.controllers.UserController;

public class User {

    private String userID;
    public String userPseudo;

    public User(String id, String pseudo){
        this.userID = id;
        this.userPseudo = pseudo;
    }

    public void setUserID(String id){
        userID = id;
    }

    public void setUserPseudo(String pseudo){
        userPseudo = pseudo;
    }

    public String getUserID(){
        return userID;
    }

    public String getUserPseudo(){
        return userPseudo;
    }

    public void connect(UserController controller){
        controller.connectUser(this);
    }

}
