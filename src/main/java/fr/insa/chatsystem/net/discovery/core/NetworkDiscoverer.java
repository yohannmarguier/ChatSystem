package fr.insa.chatsystem.net.discovery.core;

import fr.insa.chatsystem.net.discovery.config.DiscoveryConfig;
import fr.insa.chatsystem.net.discovery.events.NetworkListener;
import fr.insa.chatsystem.net.discovery.events.NetworkMsgFactory;
import fr.insa.chatsystem.net.discovery.events.NetworkMsgType;
import fr.insa.chatsystem.net.discovery.events.models.*;
import fr.insa.chatsystem.net.discovery.models.User;
import fr.insa.chatsystem.net.discovery.views.DiscoveryView;
import fr.insa.chatsystem.net.transport.udp.controllers.InterfaceUDP;

import java.net.DatagramPacket;
import java.util.logging.Logger;

/**
 * It is the interface for discovering of the network and its management.
 * It provides a connection/disconnection methods and changing pseudo method.
 */
public class NetworkDiscoverer{

    public final int DISCOVERY_PORT = 8888;

    private final DiscoveryContext cxt;

    /**
     * Instantiates the NetworkDiscover of the APP.
     *
     * @param hostUser is the client user which stores the information relative to the client.
     */
    public NetworkDiscoverer(User hostUser){
        this.cxt = DiscoveryConfig.createDiscoveryContext(new InterfaceUDP<NetworkMsgType>(DISCOVERY_PORT) {
            @Override
            public void onMsgReceived(DatagramPacket msg) {
                if(cxt.getDiscoveryState().isAuthorizedListening()){
                    String strMsg = new String(msg.getData(), 0, msg.getLength());
                    NetworkMsg netMsg = NetworkMsgFactory.fromJSONString(strMsg);
                    netMsg.handle(cxt);
                }
            }

            @Override
            public void onMsgSent(DatagramPacket msg) {
                // do nothing
            }
        }, hostUser, null);

        DiscoveryView.initialize(cxt);
        // add filter to ignore own message.
        cxt.getTransportService().addIgnoredAddress(cxt.getHostUser().getAddress().getHostAddress());
        cxt.getTransportService().start();
    }

    /**
     * If the client has not been connected yet then if initialise a connection with the pseudo.
     *
     * @param pseudo is the requested pseudo by the client.
     * @return true if the user is connected else false.
     */
    public boolean connectAs(String pseudo){
        if(cxt.getDiscoveryState() == DiscoveryState.DISCONNECTED){
            // connection init message creation
            ConnectionInitMsg msg = new ConnectionInitMsg(
                    cxt.getHostUser().getID(),
                    pseudo,
                    null,
                    DISCOVERY_PORT,
                    cxt.getHostUser().getAddress(),
                    cxt.getHostUser().getPort()
            );

            // broadcasts the message.
            cxt.getTransportService().broadcast(msg);
            cxt.setDiscoveryState(DiscoveryState.WAITING_CONNECTION_RESPONSE);

            /*
             *  WAITING THE RESPONSE
             */
            long timeoutMS = 5000;
            long start = System.currentTimeMillis();
            long counter = 0;
            while(cxt.getDiscoveryState() == DiscoveryState.WAITING_CONNECTION_RESPONSE && System.currentTimeMillis()-start <= timeoutMS){
                /*
                 * blocks while the state does not change <=> while a response is not handled /
                 * it expires at the time end of the timeout
                 */
                counter = System.currentTimeMillis()-start;
            }

            /* THE TIMEOUT has expired so You have no response => you are connected and alone in the network. */
            if(System.currentTimeMillis() - start > timeoutMS){
                System.out.println("TIMEOUT-connection : Alone in the network");
                User host = cxt.getHostUser();
                cxt.getContactList().addUser(host.getID(), pseudo, host.getAddress(), host.getPort());
                cxt.setDiscoveryState(DiscoveryState.CONNECTED);
                return true;
            }

            /**
             * The TIMEOUT has no expired so an AcceptanceMsg or a RejectionMsg has been received.
             * It returns if the client has been successfully accepted.
             */
            if(cxt.getDiscoveryState() == DiscoveryState.ACCEPTANCE_RECEIVED){
                cxt.setDiscoveryState(DiscoveryState.CONNECTED);
                return true;
            }else if (cxt.getDiscoveryState() == DiscoveryState.REJECTION_RECEIVED){
                cxt.setDiscoveryState(DiscoveryState.DISCONNECTED);
                return false;
            }else{
                // happens if the state has been changed to a incompatible state (compatible means REJECTION_RECEIVED or
                // ACCEPTANCE_RECEIVED since the connection request has been sent.
                throw new RuntimeException("Invalid discovery state: the current state is not one of those accepted.");
            }
        }else{
            return false;
        }
    }

    /**
     * if the client is connected then it initiates a disconnection from the network.
     */
    public void disconnected(){
        if(cxt.getDiscoveryState() == DiscoveryState.CONNECTED){
            // message creation.
            DisconnectionMsg msg = new DisconnectionMsg(
                    cxt.getHostUser().getID(),
                    null,
                    DISCOVERY_PORT,
                    cxt.getHostUser().getAddress(),
                    cxt.getHostUser().getPort()
            );

            // broadcast the disconnection message.
            cxt.getTransportService().broadcast(msg);
            cxt.getTransportService().stop();
            cxt.setDiscoveryState(DiscoveryState.DISCONNECTED);
        }
    }

    /**
     * if the client is connected to the network then it initiates a pseudo change request to the network.
     * it returns the response of the network.
     *
     * @param pseudo is the pseudo requested by the client.
     * @return true if the pseudo has been successfully changed else false.
     */
    public boolean changePseudo(String pseudo){
        if (cxt.getDiscoveryState() == DiscoveryState.CONNECTED){
            // pseudo change request message change.
            PseudoRequestMsg msg = new PseudoRequestMsg(
                    cxt.getHostUser().getID(),
                    pseudo,
                    null,
                    DISCOVERY_PORT,
                    cxt.getHostUser().getAddress(),
                    cxt.getHostUser().getPort()
            );

            // broadcasts the message.
            cxt.getTransportService().broadcast(msg);
            cxt.setDiscoveryState(DiscoveryState.WAITING_PSEUDO_REQUEST_RESPONSE);

            /*
             *  WAITING THE RESPONSE
             */
            long timeoutMS = 500;
            long start = System.currentTimeMillis();
            while(cxt.getDiscoveryState() == DiscoveryState.WAITING_PSEUDO_REQUEST_RESPONSE && System.currentTimeMillis()-start <= timeoutMS){
                /*
                 * blocks while the state does not change <=> while a response is not handled /
                 * it expires at the time end of the timeout
                 */
            }


            /* THE TIMEOUT  */
            if(System.currentTimeMillis() - start > timeoutMS){
                // TIMEOUT has expired : alone in the network or no response.
                cxt.setDiscoveryState(DiscoveryState.CONNECTED);
                System.out.println("TIMEOUT-pseudo");
                if(cxt.getContactList().size() == 1){
                    // Indeed, the client is alone in the network.
                    cxt.getContactList().changePseudo(cxt.getHostUser().getID(), pseudo);
                    return true;
                }else{
                    // the client is connected with an other(s) peer(s).
                    System.out.println("NetworkDiscover: No response from the network");
                    return false;
                }
            }

            // only returns if the pseudo has been changed => does not process the change. This process appends directly
            // with the ValidPseudoMsg or the InvalidPseudoMsg;
            if(cxt.getDiscoveryState() == DiscoveryState.VALID_PSEUDO_RECEIVED){
                cxt.setDiscoveryState(DiscoveryState.CONNECTED);
                return true;
            }else if(cxt.getDiscoveryState() == DiscoveryState.INVALID_PSEUDO_RECEIVED){
                cxt.setDiscoveryState(DiscoveryState.CONNECTED);
                return false;
            }else{
                // happens if the state has been changed to a incompatible state (compatible means VALID_PSEUDO_RECEIVED
                // or INVALID_PSEUDO_RECEIVED since the connection request has been sent.
                cxt.setDiscoveryState(DiscoveryState.CONNECTED);
                throw new RuntimeException("Invalid discovery state: the current state is not one of those accepted.");
            }
        }else{
            System.out.println("CAN'T change the pseudo, the user has not been connected yet.");
            return false;
        }

    }

    /**
     * Returns the state of the client in the network.
     *
     * @return the state of the client.
     */
    public DiscoveryState getState(){
        return cxt.getDiscoveryState();
    }

    public void subscribe(NetworkListener listener){
        cxt.getEventManager().subscribe(listener);
    }

    public void unsubscribe(NetworkListener listener){
        cxt.getEventManager().unsubscribe(listener);
    }
}
