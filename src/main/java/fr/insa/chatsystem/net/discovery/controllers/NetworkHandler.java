//package fr.insa.chatsystem.net.discovery.controllers;
//
//import fr.insa.chatsystem.net.discovery.core.DiscoveryContext;
//import fr.insa.chatsystem.net.discovery.models.User;
//import fr.insa.chatsystem.net.discovery.models.ContactList;
//import fr.insa.chatsystem.net.discovery.events.models.NetworkMsg;
//import fr.insa.chatsystem.net.discovery.events.NetworkMsgFactory;
//import fr.insa.chatsystem.net.transport.message.DatagramMsg;
//import fr.insa.chatsystem.net.transport.udp.UDPListerner;
//import fr.insa.chatsystem.net.transport.udp.services.ReceiverUDP;
//import fr.insa.chatsystem.net.transport.udp.services.SenderUDP;
//import org.json.JSONObject;
//
//public class NetworkHandler implements UDPListerner {
//
//    private static boolean bHandling;
//    private DiscoveryContext cxt;
//    private NetworkMsgFactory msgFactory;
//
//    private ReceiverUDP handler;
//    private SenderUDP responder;
//
//    public static void initialize(DiscoveryContext cxt){
//        if(!bHandling){
//            new NetworkHandler(cxt);
//        }
//    }
//
//    private NetworkHandler(DiscoveryContext cxt){
//        this.cxt = cxt;
//    }

//    @Override
//    public void onConnection(DatagramMsg datagramMsg) {
//        if(bHandling){
//            ContactList contactList = ContactList.getInstance();
//            System.out.println("[---HOST---] Connection request from "+datagramMsg.getAddress()+":"+datagramMsg.getPort());
//            int id = datagramMsg.getOwner();
//            String pseudo = datagramMsg.getPseudo();
//
//            boolean isPseudoAvailable = contactList.addUser(id, pseudo, datagramMsg.getAddress(),  datagramMsg.getPort());
//            try{
//                Thread.sleep(500);
//            }catch (InterruptedException e){
//                Thread.currentThread().interrupt();
//            }
//            JSONObject json = new JSONObject();
//            if(isPseudoAvailable){
//                /* Accepts Connection */
//                json.put("type", "accepted-connection");
//                json.put("contact-list", contactList.toJSON());
//
//                this.responder.sendMessage(datagramMsg.toString(), datagramMsg.getAddress(), datagramMsg.getPort());
//                System.out.println("[----------] Accepts connected");
//            }else{
//                /* Reject Connection */
//                json.put("type", "rejected-connection");
//                this.responder.sendMessage(json.toString(), datagramMsg.getAddress(), datagramMsg.getPort());
//                System.out.println("[----------] Rejects connection");
//            }
//        }
//    }

//    @Override
//    public void onAcceptConnection(DatagramMsg datagramMsg) {
//        if(!bConnected){
//            System.out.println("[---PEERS--] Connection accepted by "+datagramMsg.getAddress());
//            ContactList.getInstance().copyFromJSON(json.getJSONObject("contact-list"));
//            return;
//        }
//    }

//    @Override
//    public void onRejectConnection(DatagramMsg datagramMsg) {
//        if(!bConnected){
//            System.out.println("[---PEERS--] Connection rejected by "+datagramMsg.getAddress());
//            throw new PseudoAlreadyExistsException("A CHANGER");
//        }
//    }

//    @Override
//    public void onDisconnection(DatagramMsg datagramMsg) {
//        if(bHandling){
//            System.out.println("[---HOST---] Disconnection from "+datagramMsg.getAddress());
//            ContactList contactList = ContactList.getInstance();
//            String pseudo = contactList.getUserFromID(datagramMsg.getOwner()).getPseudo();
//            contactList.removeUser(pseudo);
//        }
//    }

//    @Override
//    public void onPseudoRequet(DatagramMsg datagramMsg) {
//        if(bHandling){
//            ContactList contactList = ContactList.getInstance();
//            System.out.println("[---HOST---] Pseudo change request from "+datagramMsg.getAddress());
//            int id = datagramMsg.getOwner();
//            String resquestedPseudo = datagramMsg.getPseudo();
//            User user =  contactList.getUserFromID(id);
//            if(user == null){
//                return;
//            }
//
//            JSONObject response = new JSONObject();
//            response.put("id", this.nId);
//            if(!contactList.containsPseudo(resquestedPseudo)){
//                /*Accepts requested pseudo*/
//                response.put("type", "valid-pseudo");
//                response.put("pseudo", datagramMsg.getPseudo());
//                contactList.changePseudo(id, resquestedPseudo);
//                responder.sendMessage(response.toString(), datagramMsg.getAddress(), datagramMsg.getPort());
//                System.out.println("[----------] Accepts new Pseudo from %s "+datagramMsg.getAddress()+":"+ datagramMsg.getPort());
//            }else{
//                /*Rejects requested pseudo*/
//                response.put("type", "invalid-pseudo");
//                responder.sendMessage(response.toString(), datagramMsg.getAddress(), datagramMsg.getPort());
//                System.out.println("[----------] Rejects new Pseudo from %s "+ datagramMsg.getAddress()+":"+ datagramMsg.getPort());
//            }
//            // check is the user who is requesting, is in the network
//        }
//    }

//    @Override
//    public void onValidPseudo(DatagramMsg datagramMsg) {
//        if(bHandling){
//            ContactList contactList = ContactList.getInstance();
//            System.out.println("[---PEERS--] Pseudo change accepted by "+datagramMsg.getAddress());
//            contactList.changePseudo(this.nId, datagramMsg.getPseudo());
//        }
//    }

//    @Override
//    public void onInvalidPseudo(DatagramMsg datagramMsg) {
//        if(bHandling){
//            System.out.println("[---PEERS--] Pseudo change rejected by "+datagramMsg.getAddress());
//            throw new PseudoAlreadyExistsException("A CHANGER");
//        }
//    }

//    @Override
//    public boolean isHandling() {
//        return bHandling;
//    }
//
//    @Override
//    public void process(DatagramMsg datagramMsg) {
//        String message = new String (datagramMsg.getPacket().getData(), 0, datagramMsg.getPacket().getLength());
//
//        JSONObject json = new JSONObject(message);
//        switch (json.getString("type")) {
//            /*//////////////////////////////////////////////
//             *                  Server Side
//             * //////////////////////////////////////////////*/
//            case "init-connection":
//                onConnection(datagramMsg);
//                break;
//            case "request-change-pseudo":
//                onPseudoRequet(datagramMsg);
//                break;
//            case "init-disconnection":
//                onDisconnection(datagramMsg);
//                break;
//            /*//////////////////////////////////////
//             *               Client side
//             * //////////////////////////////////////*/
//            case "accepted-connection":
//                onAcceptConnection(datagramMsg);
//                break;
//            case "rejected-connection":
//                onRejectConnection(datagramMsg);
//                break;
//            case "valid-pseudo":
//                onValidPseudo(datagramMsg);
//                break;
//            case "invalid-pseudo":
//                onInvalidPseudo(datagramMsg);
//                break;
//            default:
//                /* Invalid pdu */
//                if(!isConnected){
//                    System.out.println("[CONNECTION] Invalid PDU received from: "+datagramMsg.getAddress()+":"+datagramMsg.getPort());
//                }else{
//                    System.out.println("[CONNECTION] Invalid PDU received from: "+datagramMsg.getAddress()+":"+datagramMsg.getPort());
//                }
//        }
//    }
//
//    @Override
//    public void onMsgReceived(String msg) {
//        NetworkMsg netMsg = NetworkMsgFactory.fromJSONString(msg);
//        netMsg.handle(cxt);
//    }
//
//    @Override
//    public void onMsgSent(String msg) {
//        //nothings.
//    }

