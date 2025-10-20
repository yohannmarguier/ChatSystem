package main.controllers;

import main.models.User;

import java.util.HashMap;

public class UserController {

    private static HashMap<User, Boolean> connectedUsersList;
    int nbConnectedUsers;

    public UserController(){
        connectedUsersList = new HashMap<>();
    }

    public void connectUser(User connectedUser){
        UserController.connectedUsersList.put(connectedUser, true);
    }

    public void disconnectUser(User disconnectedUser){
        UserController.connectedUsersList.replace(disconnectedUser, false);
    }

    public static HashMap<User, Boolean> getConnectedUsersList(){
        return UserController.connectedUsersList;
    }
}
