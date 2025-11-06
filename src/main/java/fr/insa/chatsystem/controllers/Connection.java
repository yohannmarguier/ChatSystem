package fr.insa.chatsystem.controllers;

import fr.insa.chatsystem.models.PseudoAlreadyExistsException;
import fr.insa.chatsystem.services.ListenerUDP;
import fr.insa.chatsystem.services.SenderUDP;
import fr.insa.chatsystem.models.ContactList;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class Connection implements IConnection {

    private SenderUDP senderUDP;
    private ListenerUDP listenerUDP;
    private ContactList contactList;

    private static int TIMOUT_AT_CONNECTION = 5000; // 5s

    protected boolean isConnected = false;
    protected boolean isListening = false;

    public int port;

    public Connection(int port) {
        this.senderUDP = new SenderUDP(port);
        this.listenerUDP = new ListenerUDP(port);
        this.contactList = ContactList.getInstance();

        this.port = port;
    }

    public void start(int id, String pseudo) throws IOException, PseudoAlreadyExistsException {
        // request for connection
        this.senderUDP.open();
        this.listenerUDP.start();
        connectAs(id, pseudo, this.port);

        // Waiting for new connection
        waitingConnection();
    }

    public void stop() {
        this.senderUDP.close();
        this.listenerUDP.stop();
    }

    private void connectAs(int id, String pseudo, int port) throws IOException, PseudoAlreadyExistsException {
        try{
            String message = "[init-connection]?"+"&id="+id+"&pseudo="+pseudo+"&port="+port;
            senderUDP.BroadcastMessage(message);

            // receive the first response of the network
            DatagramPacket response = listenerUDP.receiveTimeOut(TIMOUT_AT_CONNECTION);
            processInPacket(response);
            this.isConnected = true;
        }catch (SocketTimeoutException e) {
            //The client is alone in the network.
            this.isConnected = true;
        }
    }

    private Map<String, String> extractDataFromPacket(DatagramPacket packet){
        String message = new String (packet.getData());

        int tagEnd = message.indexOf(']');
        String type = message.substring(1, tagEnd);       // "init-connection"
        String qs  = message.substring(tagEnd + 2);      // after "]?"

        Map<String,String> data = new HashMap<>();
        data.put("type",type);
        for (String pair : qs.split("&")) {
            String[] kv = pair.split("=", 2);
            data.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                    URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
        }

        return data;
    }

    private void processInPacket(DatagramPacket inPacket) throws PseudoAlreadyExistsException, IOException {
        Map<String, String> data = extractDataFromPacket(inPacket);
        int id = Integer.parseInt(data.get("id"));
        String pseudo = data.get("pseudo");

        switch (data.get("type")) {
            /*
            Server Side
            **/
            case "init-connection":
                boolean isPseudoAvailable = this.contactList.addUser(id, pseudo, inPacket.getAddress(),  inPacket.getPort());
                if (!isPseudoAvailable){
                    rejectConnection(inPacket.getAddress(), inPacket.getPort());
                }else{
                    acceptConnection(inPacket.getAddress(), inPacket.getPort());
                }
                return;
            /*
            * Client side
            * */
            case "accepted-connection":
                String contactListStr = data.get("contactList");
                this.contactList.copyFromString(contactListStr);
            case "rejected-connection":
                throw new PseudoAlreadyExistsException(pseudo);
            default:
                /*
                *
                * insert the appropriate exception
                *
                * */
                return;
        }
    }

    private void waitingConnection(){
        isListening = true;
        while(isListening){}
        return ;
    }

    private void acceptConnection(InetAddress address, int port) throws IOException {
        String message = "[accepted-connection]?&contact-list="+this.contactList.toString();
        this.senderUDP.sendMessage(message, address, port);
    }

    private void rejectConnection(InetAddress address, int port) throws IOException {
        String message = "[rejected-connection]?";
        this.senderUDP.sendMessage(message, address, port);
    }

    public boolean isConnected() {return isConnected;}
    public boolean isListening() {return isListening;}
}
