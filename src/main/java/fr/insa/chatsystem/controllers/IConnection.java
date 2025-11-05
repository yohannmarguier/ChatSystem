package fr.insa.chatsystem.controllers;

import java.io.IOException;
import java.net.DatagramPacket;
import java.util.Map;

public interface IConnection {

    public void start(int id, String Pseudo) throws IOException;
    public void stop();

    public boolean isConnected();
    public boolean isListening();
}
