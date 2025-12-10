//package fr.insa.chatsystem.net.discovery.controllers;
//
//import fr.insa.chatsystem.net.discovery.models.PseudoAlreadyExistsException;
//import fr.insa.chatsystem.net.discovery.models.User;
//import fr.insa.chatsystem.net.discovery.models.ContactList;
//import fr.insa.chatsystem.net.transport.udp.services.ReceiverUDP;
//import fr.insa.chatsystem.net.transport.udp.services.SenderUDP;
//import org.json.JSONObject;
//
//import java.io.IOException;
//import java.net.*;
//import java.util.*;
//
//public class PeerNetworkManager {
//
//    private DatagramSocket socket;
//    private final SenderUDP senderUDP;
//    private final ReceiverUDP listenerUDP;
//
//    private final ContactList contactList;
//    public final int nId;
//
//    private static final int TIMOUT = 1000;
//    private static final int TIMOUT_AT_DISCONNECTION = 1000;
//    private Thread listeningThread;// 5s
//
//    protected boolean isConnected = false;
//    protected boolean isListening = false;
//
//    protected ArrayList<String> localAddresses;
//    protected InetAddress usedAddress;
//
//    public int port; // The port which be use for waiting new Client
//
//    public PeerNetworkManager(int nId, int port) {
//        try{
//            this.socket = new DatagramSocket(port);
//        }catch (SocketException e){
//            e.printStackTrace();
//        }
//        this.nId = nId;
//        this.senderUDP = new SenderUDP(socket);
//        this.listenerUDP = new ReceiverUDP(socket);
//        this.contactList = ContactList.getInstance();
//        this.port = port;
//
//        this.localAddresses = PeerNetworkManager.getLocalAddresses();
//    }
//
//    /**
//     *Uses to connect the client to the network and then to become a new server waiting for new connections
//     *
//     * @param pseudo is
//     * @throws IOException if UDP layer fail
//     * @throws PseudoAlreadyExistsException if a external host has already a User with the same pseudo in its ContactList
//     */
//    public void start(String pseudo) throws IOException, PseudoAlreadyExistsException {
//        // request for connection
//        this.senderUDP.open();
//        this.listenerUDP.start();
//
//        System.out.println("[CONNECTION] Started !");
//        connectAs(pseudo, this.port);
//
//        // Waiting for new connection
//        waitingConnection();
//    }
//
//    /**
//     * closes properly the connection
//     */
//
//    public void stop(){
//        disconnectFromNetwork();
//        if(this.listeningThread != null){
//            try{
//                this.listeningThread.interrupt();
//            }catch (Exception e){
//                System.out.println("[SERVER-HOST] ListeningThread kill");
//            };
//        }
//
//        this.senderUDP.close();
//        this.listenerUDP.stop();
//        System.out.println("[CONNECTION] Stopped!");
//    }
//
//    /**
//     * Ask the network for a new connection from the client
//     *
//     * @param pseudo of the client
//     * @param port of the client
//     * @throws IOException if UDP layer fails during communication
//     * @throws PseudoAlreadyExistsException if a external host has already a User with the same pseudo in its ContactList
//     */
//    private void connectAs(String pseudo, int port) throws IOException, PseudoAlreadyExistsException {
//        if(!this.isConnected){
//            try{
//                JSONObject json = new JSONObject();
//                json.put("type", "init-connection");
//                json.put("id", this.nId);
//                json.put("pseudo", pseudo);
//
//                DatagramPacket response = askTheNetwork(json, TIMOUT);
//                processInPacket(response);
//                this.isConnected = true;
//                System.out.println("[CONNECTION] Connected to the Network!");
//            }catch (SocketTimeoutException e) {
//                //The client is alone in the network.
//                this.listenerUDP.resetTimeOut();
//                this.contactList.addUser(this.nId, pseudo, this.usedAddress, port);
//                this.isConnected = true;
//                System.out.println("[CONNECTION] Hey you are alone right now");
//            }
//        }
//    }
//
//    private void disconnectFromNetwork(){
//        if(!this.isConnected || this.contactList.size() == 1){
//            // not connected or alone in the network
//            return;
//        }
//        try{
//            JSONObject json = new JSONObject();
//            json.put("type", "init-disconnection");
//            json.put("id", this.nId);
//
//            this.senderUDP.BroadcastMessage(json.toString(), this.port);
//            isConnected = false;
//        }catch (Exception e){
//            e.printStackTrace();
//        }
//    }
//
//    public boolean requestPseudo(String new_pseudo) throws IOException {
//        if(!this.isConnected || this.contactList.size() == 1){
//            this.contactList.changePseudo(this.nId, new_pseudo);
//            return true;
//        }
//        try{
//            JSONObject json = new JSONObject();
//            json.put("type", "request-change-pseudo");
//            json.put("id", this.nId);
//            json.put("pseudo", new_pseudo);
//
//            DatagramPacket response = askTheNetwork(json, TIMOUT);
//            processInPacket(response);
//            return true;
//        }catch (SocketTimeoutException e) {
//            //The client is alone in the network.
//            this.listenerUDP.resetTimeOut();
//            System.out.println("[PEERS] No response from the Network!");
//            return false;
//        }catch (PseudoAlreadyExistsException e){
//            return false;
//        }
//    }
//
//    private DatagramPacket askTheNetwork(JSONObject msg, int TIMOUT) throws SocketTimeoutException{
//        try {
//            senderUDP.BroadcastMessage(msg.toString(), this.port);
//            boolean bOwnPDUreceive = false;
//            DatagramPacket response = this.listenerUDP.receiveTimeOut(TIMOUT);
//
//            if(response!=null){
//                while(this.localAddresses.contains(response.getAddress().getHostAddress())){
//                    this.usedAddress = response.getAddress();
//                    bOwnPDUreceive = true;
//                    // It received our own packet so it try to get a new packet form peers
//                    response = this.listenerUDP.receiveTimeOut(TIMOUT);
//                }
//            }
//            return response;
//        }catch (SocketTimeoutException e){
//            this.listenerUDP.resetTimeOut();
//            throw e;
//        }catch (IOException e){
//            e.printStackTrace();
//            return null;
//        }
//    }
//
//    /**
//     * Process the appropriate action to do corresponding on the type of the DataPacket inPacket.
//     * There are four cases :
//     * - The "init-connection" where the packet passed in argument ask for connection
//     * - the "accepted-connection" where the packet passed in argument is a response for a connection request
//     * - the "rejected-connection" where the packet passed in argument is a response for a connection request
//     * - the "request-new-pseudo" where the packet passed in argument is a request from a User for change his pseudo in the network
//     * - the "accepted-new-pseudo" where the packed passed in argument is the validation for changing the pseudo
//     *
//     * @param inPacket is the DatagramPaquet to process
//     * @throws PseudoAlreadyExistsException if a external host has already a User with the same pseudo in its ContactList
//     * @throws IOException if UDP layer fails during communication
//     */
//    private void processInPacket(DatagramPacket inPacket) throws PseudoAlreadyExistsException, IOException {
//        String message = new String (inPacket.getData(), 0, inPacket.getLength());
//
//        JSONObject json = new JSONObject(message);
//        switch (json.getString("type")) {
//            /*//////////////////////////////////////////////
//            *                  Server Side
//            * //////////////////////////////////////////////*/
//            case "init-connection":
//                onConnection(inPacket, json);
//                break;
//            case "request-change-pseudo":
//                onRequestPseudo(inPacket, json);
//                break;
//            case "init-disconnection":
//                onDisconnection(inPacket, json);
//                break;
//            /*//////////////////////////////////////
//            *               Client side
//            * //////////////////////////////////////*/
//            case "accepted-connection":
//                onAcceptConnection(inPacket, json);
//                break;
//            case "rejected-connection":
//                onRejectConnection(inPacket, json);
//                break;
//            case "valid-pseudo":
//                onValidPseudo(inPacket, json);
//                break;
//            case "invalid-pseudo":
//                onInvalidPseudo(inPacket, json);
//                break;
//            default:
//                /* Invalid pdu */
//                if(!isConnected){
//                    System.out.println("[CONNECTION] Invalid PDU received from: "+inPacket.getAddress()+":"+inPacket.getPort());
//                }else{
//                    System.out.println("[CONNECTION] Invalid PDU received from: "+inPacket.getAddress()+":"+inPacket.getPort());
//                }
//        }
//    }
//
//    private void onConnection(DatagramPacket inPacket, JSONObject data) throws IOException {
//        if(isListening){
//            System.out.println("[---HOST---] Connection request from "+inPacket.getAddress()+":"+inPacket.getPort());
//            int id = data.getInt("id");
//            String pseudo = data.getString("pseudo");
//
//            boolean isPseudoAvailable = this.contactList.addUser(id, pseudo, inPacket.getAddress(),  inPacket.getPort());
//            try{
//                Thread.sleep(500);
//            }catch (InterruptedException e){
//                Thread.currentThread().interrupt();
//            }
//            JSONObject json = new JSONObject();
//            if(isPseudoAvailable){
//                /* Accepts Connection */
//                json.put("type", "accepted-connection");
//                json.put("contact-list", this.contactList.toJSON());
//
//                this.senderUDP.sendMessage(json.toString(), inPacket.getAddress(), inPacket.getPort());
//                System.out.println("[----------] Accepts connected");
//            }else{
//                /* Reject Connection */
//                json.put("type", "rejected-connection");
//                this.senderUDP.sendMessage(json.toString(), inPacket.getAddress(), inPacket.getPort());
//                System.out.println("[----------] Rejects connection");
//            }
//        }
//    }
//
//
//    private void onAcceptConnection(DatagramPacket inPacket, JSONObject json){
//        if(!isConnected){
//            System.out.println("[---PEERS--] Connection accepted by "+inPacket.getAddress());
//            ContactList.getInstance().copyFromJSON(json.getJSONObject("contact-list"));
//            return;
//        }
//    }
//
//    private void onRejectConnection(DatagramPacket inPacket, JSONObject json) throws PseudoAlreadyExistsException{
//        if(!isConnected){
//            System.out.println("[---PEERS--] Connection rejected by "+inPacket.getAddress());
//            throw new PseudoAlreadyExistsException("A CHANGER");
//        }
//    }
//
//    private void onDisconnection(DatagramPacket inPacket, JSONObject json){
//        if(isListening){
//            System.out.println("[---HOST---] Disconnection from "+inPacket.getAddress());
//            int id = json.getInt("id");
//            String pseudo = this.contactList.getUserFromID(id).getPseudo();
//            this.contactList.removeUser(pseudo);
//        }
//    }
//
//    private void onRequestPseudo(DatagramPacket inPacket, JSONObject json) throws IOException {
//        if(isListening){
//            System.out.println("[---HOST---] Pseudo change request from "+inPacket.getAddress());
//            int id = json.getInt("id");
//            String resquestedPseudo = json.getString("pseudo");
//            User user =  this.contactList.getUserFromID(id);
//            if(user == null){
//                return;
//            }
//
//            JSONObject response = new JSONObject();
//            response.put("id", id);
//            if(!this.contactList.containsPseudo(resquestedPseudo)){
//                /*Accepts requested pseudo*/
//                response.put("type", "valid-pseudo");
//                response.put("pseudo", json.getString("pseudo"));
//                this.contactList.changePseudo(id, resquestedPseudo);
//                this.senderUDP.sendMessage(response.toString(), inPacket.getAddress(), inPacket.getPort());
//                System.out.println("[----------] Accepts new Pseudo from %s "+inPacket.getAddress()+":"+ inPacket.getPort());
//            }else{
//                /*Rejects requested pseudo*/
//                response.put("type", "invalid-pseudo");
//                this.senderUDP.sendMessage(response.toString(), inPacket.getAddress(), inPacket.getPort());
//                System.out.println("[----------] Rejects new Pseudo from %s "+ inPacket.getAddress()+":"+ inPacket.getPort());
//            }
//            // check is the user who is requesting, is in the network
//        }
//    }
//
//    private void onValidPseudo(DatagramPacket inPacket, JSONObject json){
//        if(isListening){
//            System.out.println("[---PEERS--] Pseudo change accepted by "+inPacket.getAddress());
//            this.contactList.changePseudo(this.nId, json.getString("pseudo"));
//        }
//    }
//
//    private void onInvalidPseudo(DatagramPacket inPacket, JSONObject json) throws PseudoAlreadyExistsException{
//        if(isListening){
//            System.out.println("[---PEERS--] Pseudo change rejected by "+inPacket.getAddress());
//            throw new PseudoAlreadyExistsException("A CHANGER");
//        }
//    }
//
//    /**
//     * Starts a new thread which waits for new connection from future new user. It handles all DatagramPacket and passes it
//     * to the processInPacket();
//     */
//    private void waitingConnection(){
//        this.isListening = true;
//
//        /* Thread which listen for new connection */
//        this.listeningThread = new Thread(()->{
//            System.out.println("[CONNECTION] Listening for new connection!");
//            while(true) {
//                try {
//                    //ContactList.getInstance().print();
//                    DatagramPacket packet = this.listenerUDP.receive();
//                    if(!localAddresses.contains(packet.getAddress().getHostAddress())){
//                        processInPacket(packet);
//                    }
//                } catch (SocketTimeoutException e) {
//                    this.listenerUDP.resetTimeOut();
//                } catch (Exception e) {
//                    System.out.println("[CONNECTION]: Packet received is a response not a request ");
//                    System.out.println(e.getMessage());
//                    System.exit(-2);
//                }
//            }
//        }, "LISTENING THREAD");
//        this.listeningThread.start();
//    }
//
//    public boolean isConnected() {return isConnected;}
//    public boolean isListening() {return isListening;}
//
//    /*--------------------------------------Static-Methods--------------------------*/
//
//    /**
//     * Return the address of the machine. It guaranties to not return 127.0.0.1
//     *
//     * @return address of the machine or null if SocketException is raised
//     */
//    private static ArrayList<String> getLocalAddresses(){
//        ArrayList<String> localAdresses = new ArrayList<>();
//        localAdresses.add("127.0.0.1");
//        try{
//            Enumeration en = NetworkInterface.getNetworkInterfaces();
//            while(en.hasMoreElements()){
//                NetworkInterface ni=(NetworkInterface) en.nextElement();
//                Enumeration ee = ni.getInetAddresses();
//                for (InetAddress ia : Collections.list(ni.getInetAddresses())) {
//                    String str = ia.getHostAddress();
//
//                    // only addresses like xxx.xxx.xxx.xxx
//                    if (str.matches("^([0-9]{1,3}\\.){3}[0-9]{1,3}$") && !str.equals("127.0.0.1")) {
//                        localAdresses.add(str);
//                    }
//                }
//            }
//            return localAdresses;
//        }catch (SocketException e){
//            e.printStackTrace();
//            return localAdresses;
//        }
//    }
//
//    /**
//     *return a Map<String,String> map where map.get(att) is equal to the value of the attributes passed in the packet.
//     * The map will at least has a attribute "type" which is contained in the header of the DatagramPacket such as
//     * [type]
//     *
//     * @param packet is a DatagramPacket fill by a String in this format : [type]?&att1=v1&att2=v2...&attx=vx
//     * @return a Map<String,String> map where map.get(att) is equal to the value of the attributes passed in the packet
//     */
//    private static Map<String, String> extractDataFromPacket(DatagramPacket packet){
//        String message = new String (packet.getData(), 0, packet.getLength());
//
//        JSONObject json = new JSONObject(message);
//        Map<String, String> map = new HashMap<>();
//        for(String key : json.keySet()){
//            map.put(key, json.getString(key));
//        }
//        return map;
//    }
//}
