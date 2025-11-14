package fr.insa.chatsystem.controllers;

import fr.insa.chatsystem.models.JSONSerializable;
import fr.insa.chatsystem.models.PseudoAlreadyExistsException;
import fr.insa.chatsystem.services.ListenerUDP;
import fr.insa.chatsystem.services.SenderUDP;
import fr.insa.chatsystem.models.ContactList;
import org.json.JSONObject;

import javax.xml.transform.Source;
import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

public class PeerNetworkManager {

    private DatagramSocket socket;
    private SenderUDP senderUDP;
    private ListenerUDP listenerUDP;

    private ContactList contactList;

    private static int TIMOUT_AT_CONNECTION = 10000;
    private Thread listeningThread;// 5s

    protected boolean isConnected = false;
    protected boolean isListening = false;

    public int port; // The port which be use for waiting new Client

    public PeerNetworkManager(int port) {
        try{
            this.socket = new DatagramSocket(port);
        }catch (SocketException e){
            e.printStackTrace();
        }
        this.senderUDP = new SenderUDP(socket);
        this.listenerUDP = new ListenerUDP(socket);
        System.out.printf("PORT = %d/%d\n", this.senderUDP.getPort(), this.listenerUDP.getPort());
        this.contactList = ContactList.getInstance();

        this.port = port;
    }

    /**
     *Uses to connect the client to the network and then to become a new server waiting for new connections
     *
     * @param id is the unique id the host
     * @param pseudo is
     * @throws IOException if UDP layer fail
     * @throws PseudoAlreadyExistsException if a external host has already a User with the same pseudo in its ContactList
     */
    public void start(int id, String pseudo) throws IOException, PseudoAlreadyExistsException {
        // request for connection
        this.senderUDP.open();
        this.listenerUDP.start();

        System.out.println("[CONNECTION] Started!");
        connectAs(id, pseudo, this.port);

        System.out.println(ContactList.getInstance());

        // Waiting for new connection
        waitingConnection();
    }

    /**
     * closes properly the connection
     */
    public void stop(){
        this.senderUDP.close();
        this.listenerUDP.stop();
        if(this.listeningThread != null){
            try{
                this.listeningThread.join();
            }catch (InterruptedException e){
                System.out.println("[SERVER-HOST] ListeningThread kill");
            };
        }
        System.out.println("[CONNECTION] Stopped!");
    }

    /**
     * Ask the network for a new connection from the client
     *
     * @param id is the unique id the host
     * @param pseudo of the client
     * @param port of the client
     * @throws IOException if UDP layer fails during communication
     * @throws PseudoAlreadyExistsException if a external host has already a User with the same pseudo in its ContactList
     */
    private void connectAs(int id, String pseudo, int port) throws IOException, PseudoAlreadyExistsException {
        if(!this.isConnected){
            try{
                JSONObject json = new JSONObject();
                json.put("type", "init-connection");
                json.put("id", id);
                json.put("pseudo", pseudo);

                senderUDP.BroadcastMessage(json.toString(), this.port);

                boolean bOwnPDUreceive = false;
                DatagramPacket response = this.listenerUDP.receiveTimeOut(TIMOUT_AT_CONNECTION);

                if(response!=null){
                    String localAddress = PeerNetworkManager.getLocalAddress();
                    if(response.getAddress().getHostAddress().equals(localAddress)){
                        bOwnPDUreceive = true;
                        // It received our own packet so it try to get a new packet form peers
                        response = this.listenerUDP.receiveTimeOut(TIMOUT_AT_CONNECTION);
                    }
                }
                processInPacket(response);
                this.isConnected = true;
            }catch (SocketTimeoutException e) {
                //The client is alone in the network.
                ContactList.getInstance().addUser(id, pseudo, InetAddress.getByName(PeerNetworkManager.getLocalAddress()), port);
                this.isConnected = true;
            }
            this.listenerUDP.resetTimeOut();
            System.out.println("[CLIENT-HOST] Connected to server!");
        }
    }

    private void changePseudo(int id, String new_pseudo) throws IOException, PseudoAlreadyExistsException {
        try{
            JSONObject json = new JSONObject();
            json.put("type", "request-change-pseudo");
            json.put("id", id);
            json.put("pseudo", new_pseudo);
            json.put("port", this.port);
            senderUDP.BroadcastMessage(json.toString(), this.port);

            //local address of the machine
            boolean bOwnPDUreceive = false;
            DatagramPacket response=listenerUDP.receiveTimeOut(TIMOUT_AT_CONNECTION);
            InetAddress hostAddress = InetAddress.getLocalHost();

            // receive the first response of the network
            if(response!=null && !response.getAddress().getHostAddress().equals(PeerNetworkManager.getLocalAddress())){
                processInPacket(response);
            }
            this.isConnected = true;
        }catch (SocketTimeoutException e) {
            //The client is alone in the network.
            this.isConnected = true;
        }
        this.listenerUDP.resetTimeOut();
        System.out.println("[CLIENT-HOST] Connected to server!");
    }

    /**
     * Process the appropriate action to do corresponding on the type of the DataPacket inPacket.
     * There are four cases :
     * - The "init-connection" where the packet passed in argument ask for connection
     * - the "accepted-connection" where the packet passed in argument is a response for a connection request
     * - the "rejected-connection" where the packet passed in argument is a response for a connection request
     * - the "request-new-pseudo" where the packet passed in argument is a request from a User for change his pseudo in the network
     * - the "accepted-new-pseudo" where the packed passed in argument is the validation for changing the pseudo
     *
     * @param inPacket is the DatagramPaquet to process
     * @throws PseudoAlreadyExistsException if a external host has already a User with the same pseudo in its ContactList
     * @throws IOException if UDP layer fails during communication
     */
    private void processInPacket(DatagramPacket inPacket) throws PseudoAlreadyExistsException, IOException {
         //Map<String, String> data = PeerNetworkManager.extractDataFromPacket(inPacket);

        String message = new String (inPacket.getData(), 0, inPacket.getLength());

        JSONObject json = new JSONObject(message);
        switch (json.getString("type")) {
            /*//////////////////////////////////////////////
            *                  Server Side
            * //////////////////////////////////////////////*/
            case "init-connection":
                if(isListening){
                    int id = json.getInt("id");
                    String pseudo = json.getString("pseudo");
                    System.out.printf("[SERVER-HOST] Init Connection Request from %s\n", pseudo);

                    boolean isPseudoAvailable = this.contactList.addUser(id, pseudo, inPacket.getAddress(),  inPacket.getPort());
                    try{
                        Thread.sleep(5000);
                    }catch (InterruptedException e){
                        Thread.currentThread().interrupt();
                    }
                    if (!isPseudoAvailable){
                        rejectConnection(inPacket.getAddress(), inPacket.getPort());
                    }else{
                        acceptConnection(inPacket.getAddress(), inPacket.getPort());
                        System.out.println(ContactList.getInstance());
                    }
                    return;
                }
            case "request-change-pseudo":
                if(isListening){
                    int id = json.getInt("id");
                    String pseudo = json.getString("pseudo");
                    // check is the user who is requesting, is in the network
                }
                return;
            /*//////////////////////////////////////
            *               Client side
            * //////////////////////////////////////*/
            case "accepted-connection":
                if(!isConnected){
                    System.out.printf("[CLIENT-HOST] Accepted connection from %s\n", "A CHANGER");
                    this.contactList.copyFromJSON(json.getJSONObject("contact-list"));
                    return;
                }
            case "rejected-connection":
                if(!isConnected){
                    System.out.println("[CLIENT-HOST] Rejected connection from server!");
                    throw new PseudoAlreadyExistsException("A CHANGER");
                }
            case "accepted-new-pseudo":
                return;
            default:
                /* Random pdu */
                if(!isConnected){
                    System.out.println("[CLIENT-HOST] Invalid PDU received from: "+inPacket.getAddress()+":"+inPacket.getPort());
                }else{
                    System.out.println("[SERVER-HOST] Invalid PDU received from: "+inPacket.getAddress()+":"+inPacket.getPort());
                }
                return;
        }
    }

    /**
     * Starts a new thread which waits for new connection from future new user. It handles all DatagramPacket and passes it
     * to the processInPacket();
     */
    private void waitingConnection(){
        this.isListening = true;

        /* Thread which listen for new connection */
        this.listeningThread = new Thread(()->{
            System.out.println("[SERVER-HOST] Listening for new connection!");
            while(true) {
                try {
                    DatagramPacket packet = this.listenerUDP.receive();
                    processInPacket(packet);
                } catch (IOException e) {
                    System.out.println("[SERVER_HOST]: " + e.getMessage());
                } catch (Exception e) {
                    System.out.println("[SERVER-HOST]: Packet received is a response not a request ");
                }
            }
        }, "SERVER-HOST");
        this.listeningThread.start();
    }

    /**
     * Creates and sends a message to the application at (address, port) with the type "accepted-connection" and it fills
     * the message with its own ContactList
     *
     * @param address is the address of the machine which has initiated the connection
     * @param port is the port of the machine at the 'address' which has initiated the connection
     * @throws IOException if sending the message fails
     */
    private void acceptConnection(InetAddress address, int port) throws IOException {
        JSONObject json = new JSONObject();
        json.put("type", "accepted-connection");
        json.put("contact-list", this.contactList.toJSON());

        this.senderUDP.sendMessage(json.toString(), address, port);
        System.out.printf("[SERVER-HOST] Accepts connection from %s port: %s\n", address, port);
    }

    /**
     * Creates and sends a message to the application at (address, port) with the type "rejected-connection"
     *
     * @param address is the address of the machine which has initiated the connection
     * @param port is the port of the machine at the 'address' which has initiated the connection
     * @throws IOException if sending the message fails
     */
    private void rejectConnection(InetAddress address, int port) throws IOException {
        JSONObject json = new JSONObject();
        json.put("type", "rejected-connection");
        this.senderUDP.sendMessage(json.toString(), address, port);
        System.out.printf("[SERVER-HOST] Rejects connection from %s port: %s\n", address, port);
    }

    public boolean isConnected() {return isConnected;}
    public boolean isListening() {return isListening;}

    /*--------------------------------------Static-Methods--------------------------*/

    /**
     * Return the address of the machine. It guaranties to not return 127.0.0.1
     *
     * @return address of the machine or null if SocketException is raised
     */
    private static String getLocalAddress(){
        try{
            Enumeration en = NetworkInterface.getNetworkInterfaces();
            while(en.hasMoreElements()){
                NetworkInterface ni=(NetworkInterface) en.nextElement();
                Enumeration ee = ni.getInetAddresses();
                for (InetAddress ia : Collections.list(ni.getInetAddresses())) {
                    String str = ia.getHostAddress();

                    // only addresses like xxx.xxx.xxx.xxx
                    if (str.matches("^([0-9]{1,3}\\.){3}[0-9]{1,3}$") && !str.equals("127.0.0.1")) {
                        return str;
                    }
                }
            }
        }catch (SocketException e){
            e.printStackTrace();
        }
        return null;
    }

    /**
     *return a Map<String,String> map where map.get(att) is equal to the value of the attributes passed in the packet.
     * The map will at least has a attribute "type" which is contained in the header of the DatagramPacket such as
     * [type]
     *
     * @param packet is a DatagramPacket fill by a String in this format : [type]?&att1=v1&att2=v2...&attx=vx
     * @return a Map<String,String> map where map.get(att) is equal to the value of the attributes passed in the packet
     */
    private static Map<String, String> extractDataFromPacket(DatagramPacket packet){
        String message = new String (packet.getData(), 0, packet.getLength());

        JSONObject json = new JSONObject(message);
        Map<String, String> map = new HashMap<>();
        for(String key : json.keySet()){
            map.put(key, json.getString(key));
        }
        return map;
    }
}
