package fr.insa.chatsystem.controllers;

import fr.insa.chatsystem.models.PseudoAlreadyExistsException;
import fr.insa.chatsystem.services.ListenerUDP;
import fr.insa.chatsystem.services.SenderUDP;
import fr.insa.chatsystem.models.ContactList;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

public class Connection implements IConnection {

    private SenderUDP senderUDP;
    private ListenerUDP listenerUDP;
    private ContactList contactList;

    private static int TIMOUT_AT_CONNECTION = 5000;
    private Thread listeningThread;// 5s

    protected boolean isConnected = false;
    protected boolean isListening = false;

    public int port; // The port which be use for waiting new Client

    public Connection(int port) {
        this.senderUDP = new SenderUDP();
        this.listenerUDP = new ListenerUDP(port);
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
        try{
            String message = "[init-connection]?"+"id="+id+"&pseudo="+pseudo+"&port="+port;
            senderUDP.BroadcastMessage(message, this.port);

            //local address of the machine
            boolean bOwnPDUreceive = false;
            DatagramPacket response=listenerUDP.receiveTimeOut(TIMOUT_AT_CONNECTION);
            InetAddress hostAddress = InetAddress.getLocalHost();

//            while(response == null){
//                response=this.listenerUDP.receiveTimeOut(TIMOUT_AT_CONNECTION, InetAddress.getLocalHost());
//            }

//           while(!bOwnPDUreceive){
//                response = listenerUDP.receiveTimeOut(TIMOUT_AT_CONNECTION);
//
//                // get nId
//                String str = new String (response.getData(), 0, response.getLength());
//                int tagEnd = message.indexOf(']');
//                String qs  = message.substring(tagEnd + 2);
//                int nId = Integer.parseInt(qs.split("&")[0].split("=", 2)[0]);
//
//            }

            // receive the first response of the network
            if(response!=null && !response.getAddress().getHostAddress().equals(Connection.getLocalAddress())){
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
     *return a Map<String,String> map where map.get(att) is equal to the value of the attributes passed in the packet.
     * The map will at least has a attribute "type" which is contained in the header of the DatagramPacket such as
     * [type]
     *
     * @param packet is a DatagramPacket fill by a String in this format : [type]?&att1=v1&att2=v2...&attx=vx
     * @return a Map<String,String> map where map.get(att) is equal to the value of the attributes passed in the packet
     */
    private Map<String, String> extractDataFromPacket(DatagramPacket packet){
        String message = new String (packet.getData(), 0, packet.getLength());

        int tagEnd = message.indexOf(']');
        String type = message.substring(1, tagEnd);
        // get everything after "]?"
        String qs  = message.substring(tagEnd + 2);

        Map<String,String> data = new HashMap<>();
        data.put("type",type);
        for (String pair : qs.split("&")) {
            String[] kv = pair.split("=", 2);
            data.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                    URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
        }

        return data;
    }

    /**
     * Process the appropriate action to do corresponding on the type of the DataPacket inPacket.
     * There are four cases :
     * - The "init-connection" where the packet passed in argument ask for connection
     * - the "accepted-connection" where the packet passed in argument is a response for a connection request
     * - the "rejected-connection" where the packet passed in argument is a response for a connection request
     * - the "new-pseudo" where the packet passed in argument is a request from a User for change his pseudo in the network
     *
     * @param inPacket is the DatagramPaquet to process
     * @throws PseudoAlreadyExistsException if a external host has already a User with the same pseudo in its ContactList
     * @throws IOException if UDP layer fails during communication
     */
    private void processInPacket(DatagramPacket inPacket) throws PseudoAlreadyExistsException, IOException {
        Map<String, String> data = extractDataFromPacket(inPacket);
        int id = Integer.parseInt(data.get("id"));
        String pseudo = data.get("pseudo");

        switch (data.get("type")) {
            /*
            Server Side
            **/
            case "init-connection":
                System.out.printf("[SERVER-HOST] Init Connection Request from %s\n", pseudo);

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
                System.out.printf("[CLIENT-HOST] Accepted connection from %s\n", pseudo);
                String contactListStr = data.get("contactList");
                this.contactList.copyFromString(contactListStr);
                return;
            case "rejected-connection":
                System.out.println("[CLIENT-HOST] Rejected connection from server!");
                throw new PseudoAlreadyExistsException(pseudo);
            case "new-pseudo":
                return;
            default:
                /*
                *
                * insert the appropriate exception
                *
                * */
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
                } catch (PseudoAlreadyExistsException e) {
                    System.out.println("[SERVER-HOST]: Packet received is a response not a request ");
                }
            }
        }, "SERVER-HOST");
        this.listeningThread.start();
        return ;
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
        String message = "[accepted-connection]?contactList="+this.contactList.toString();
        this.senderUDP.sendMessage(message, address, port);
    }

    /**
     * Creates and sends a message to the application at (address, port) with the type "rejected-connection"
     *
     * @param address is the address of the machine which has initiated the connection
     * @param port is the port of the machine at the 'address' which has initiated the connection
     * @throws IOException if sending the message fails
     */
    private void rejectConnection(InetAddress address, int port) throws IOException {
        String message = "[rejected-connection]?";
        this.senderUDP.sendMessage(message, address, port);
    }

    public boolean isConnected() {return isConnected;}
    public boolean isListening() {return isListening;}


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
                while(ee.hasMoreElements()) {
                    InetAddress ia= (InetAddress) ee.nextElement();
                    String str = ia.getHostAddress();
                    if(7 <= str.length() && str.length() <= 15 && !str.equals("127.0.0.1") && !str.equals("0.0.0.0")){
                        return str;
                    }

                }
            }
        }catch (SocketException e){
            e.printStackTrace();
        }
        return null;
    }
}
