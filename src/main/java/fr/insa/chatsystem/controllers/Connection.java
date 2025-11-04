package fr.insa.chatsystem.controllers;

import fr.insa.chatsystem.ListenerUDP;
import fr.insa.chatsystem.SenderUDP;
import fr.insa.chatsystem.models.ContactList;

import java.io.IOException;

public class Connection {

    private SenderUDP senderUDP;
    private ListenerUDP listenerUDP;
    private ContactList contactList;

    protected boolean isConnected = false;

    public int port;

    public Connection(int port) {
        this.senderUDP = new SenderUDP();
        this.listenerUDP = new ListenerUDP(port);
        this.contactList = ContactList.getInstance();

        this.port = port;
    }

    public void start(String pseudo) throws IOException {
        if (!connectAs(pseudo)){
            throw new IOException("Invalid Pseudo : " + pseudo + " is already in use");
        }
        isConnected = true;
        listening();
    }

    private boolean connectAs(String hostname){
        return false;
    }

    private void disconnect(){}

    private void listening(){}

    public boolean isConnected() {return isConnected;}
}
