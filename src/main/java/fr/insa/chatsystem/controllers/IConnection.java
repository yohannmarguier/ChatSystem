package fr.insa.chatsystem.controllers;

import fr.insa.chatsystem.models.PseudoAlreadyExistsException;

import java.io.IOException;

public interface IConnection {

    public void start(int id, String Pseudo) throws IOException, PseudoAlreadyExistsException;
    public void stop();

    public boolean isConnected();
    public boolean isListening();
}
