package fr.insa.chatsystem.net.discovery.views;

import fr.insa.chatsystem.net.discovery.core.DiscoveryContext;
import fr.insa.chatsystem.net.discovery.events.NetworkListener;
import fr.insa.chatsystem.net.discovery.events.models.*;
import fr.insa.chatsystem.net.transport.udp.IOContext;

import java.net.InetAddress;

public class DiscoveryView implements NetworkListener {

    public DiscoveryContext cxt;

    private DiscoveryView(DiscoveryContext cxt){
        this.cxt = cxt;
    }

    public static void initialize(DiscoveryContext cxt){
        new DiscoveryView(cxt);
    }


    @Override
    public void onConnectionRequest(ConnectionInitMsg msg) {

    }

    @Override
    public void onDisconnection(DisconnectionMsg msg) {

    }

    @Override
    public void onPseudoChangeRequest(PseudoRequestMsg msg) {

    }

    @Override
    public void onConnectionAcceptance(AcceptanceMsg msg) {

    }

    @Override
    public void onConnectionRejection(RejectionMsg msg) {

    }

    @Override
    public void onValidPseudo(ValidPseudoMsg msg) {

    }

    @Override
    public void onInvalidPseudo(InvalidPseudoMsg msg) {

    }
}
