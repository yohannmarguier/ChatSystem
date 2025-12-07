package fr.insa.chatsystem.net.discovery.views;

import fr.insa.chatsystem.net.discovery.core.DiscoveryContext;
import fr.insa.chatsystem.net.discovery.events.NetworkListener;
import fr.insa.chatsystem.net.transport.udp.IOContext;

import java.net.InetAddress;

public class DiscoveryView implements NetworkListener {

    public DiscoveryContext cxt;

    private DiscoveryView(DiscoveryContext cxt){
        this.cxt = cxt;
    }

    public static void initialize(DiscoveryContext cxt){
        new DiscoveryView();
    }


    @Override
    public void onConnectionRequest(int id, String requestedPseudo, InetAddress address) {

    }

    @Override
    public void onDisconnection(int id, InetAddress address) {

    }

    @Override
    public void onPseudoChangeRequest(int id, String pseudo, InetAddress address) {

    }

    @Override
    public void onConnectionAcceptance(int id, InetAddress address) {

    }

    @Override
    public void onConnectionRejection(int id, InetAddress address) {

    }

    @Override
    public void onValidPseudo(int id, InetAddress address, String acceptedPseudo) {

    }

    @Override
    public void onInvalidPseudo(int id, InetAddress address, String rejectedPseudo) {

    }
}
