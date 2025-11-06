package fr.insa.chatsystem.controllers;

import fr.insa.chatsystem.models.PseudoAlreadyExitExeption;

import java.io.IOException;
import java.net.DatagramPacket;
import java.util.Map;

public interface IConnection {

    public void start(int id, String Pseudo) throws IOException, PseudoAlreadyExitExeption;
    public void stop();

    public boolean isConnected();
    public boolean isListening();
}
