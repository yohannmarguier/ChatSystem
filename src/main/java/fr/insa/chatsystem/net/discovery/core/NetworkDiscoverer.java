package fr.insa.chatsystem.net.discovery.core;

import fr.insa.chatsystem.net.discovery.config.DiscoveryConfig;
import fr.insa.chatsystem.net.discovery.controllers.NetworkHandler;
import fr.insa.chatsystem.net.discovery.events.NetworkMsgFactory;
import fr.insa.chatsystem.net.discovery.events.NetworkMsgType;
import fr.insa.chatsystem.net.discovery.events.models.*;
import fr.insa.chatsystem.net.discovery.models.User;
import fr.insa.chatsystem.net.discovery.views.DiscoveryView;
import fr.insa.chatsystem.net.transport.udp.controllers.InterfaceUDP;

import java.util.logging.Logger;

/**
 * It is the interface for discovering of the network and its management.
 * It provides a connection/disconnection methods and changing pseudo method.
 */
public class NetworkDiscoverer{

    private final DiscoveryContext cxt;

    public NetworkDiscoverer(User hostUser){
        this.cxt = DiscoveryConfig.createDiscoveryContext(new InterfaceUDP<NetworkMsgType>(555) {
            @Override
            public void onMsgReceived(String msg) {
                NetworkMsg netMsg = NetworkMsgFactory.fromJSONString(msg);
                netMsg.handle(cxt);
            }

            @Override
            public void onMsgSent(String msg) {
                // nothing
            }
        }, hostUser, new Logger());

        DiscoveryView.initialize(cxt);
        NetworkHandler.initialize(cxt);

    }

    public boolean connectAs(String pseudo){
        ConnectionInitMsg msg = new ConnectionInitMsg(cxt.getHostUser().getID(), pseudo, null, 0);
        cxt.getTransportService().broadcast(msg);
        cxt.setDiscoveryState(DiscoveryState.WAITING_CONNECTION_RESPONSE);

        /*
         *  WAITING THE RESPONSE
         */
        long timeoutMS = 500;
        long start = System.currentTimeMillis();
        while(cxt.getDiscoveryState() == DiscoveryState.WAITING_CONNECTION_RESPONSE|| System.currentTimeMillis()-start <= timeoutMS){
            // nop
        }

        /* THE TIMEOUT  */
        if(System.currentTimeMillis() - start > timeoutMS){
            System.out.println("TIMEOUT-connection");
            cxt.setDiscoveryState(DiscoveryState.DISCONNECTED);
            return false;
        }
        return true;

    }

    public void disconnected(){
        if(cxt.getDiscoveryState() == DiscoveryState.CONNECTED){
            DisconnectionMsg msg = new DisconnectionMsg(cxt.getHostUser().getID(), null, 0);
            broadcast(msg);
            cxt.setDiscoveryState(DiscoveryState.DISCONNECTED);
        }
    }

    public boolean changePseudo(String pseudo){
        PseudoRequestMsg msg = new PseudoRequestMsg(cxt.getHostUser().getID(), pseudo);
        broadcast(msg);
        cxt.setDiscoveryState(DiscoveryState.WAITING_PSEUDO_REQUEST_RESPONSE);

        /**
         *  WAITING THE RESPONSE
         */
        long timeoutMS = 500;
        long start = System.currentTimeMillis();
        while(cxt.getDiscoveryState() == DiscoveryState.WAITING_PSEUDO_REQUEST_RESPONSE || System.currentTimeMillis()-start <= timeoutMS){
            // nop
        }

        cxt.setDiscoveryState(DiscoveryState.CONNECTED);
        /* THE TIMEOUT  */
        if(System.currentTimeMillis() - start > timeoutMS){
            System.out.println("TIMEOUT-pseudo");
            return false;
        }
        return true;
    }
}
