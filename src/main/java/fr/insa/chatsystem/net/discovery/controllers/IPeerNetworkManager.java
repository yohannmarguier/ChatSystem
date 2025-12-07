package fr.insa.chatsystem.net.discovery.controllers;

public interface IPeerNetworkManager {

    boolean connectAs(String pseudo);
    boolean disconnectFromNetwork();

    int getPeersNumber();
    int updateNetwork();

    boolean changePseudo();
}
