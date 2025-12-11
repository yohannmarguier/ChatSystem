package fr.insa.chatsystem.net.discovery.core;

import fr.insa.chatsystem.net.discovery.events.NetworkEventManager;
import fr.insa.chatsystem.net.discovery.events.NetworkMsgType;
import fr.insa.chatsystem.net.discovery.models.ContactList;
import fr.insa.chatsystem.net.discovery.models.User;
import fr.insa.chatsystem.net.transport.udp.controllers.InterfaceUDP;

import java.util.logging.Logger;

public final class DiscoveryContext {

    private DiscoveryState discoveryState;
    private final InterfaceUDP<NetworkMsgType> transportService;
    private final NetworkEventManager eventManager;
    private final ContactList contactList;
    private final User hostUser;
    private final Logger logger;

    public DiscoveryContext(DiscoveryState discoveryState, InterfaceUDP<NetworkMsgType> transportService, NetworkEventManager eventManager, ContactList contactList, User hostUser, Logger logger) {
        this.discoveryState = discoveryState;
        this.transportService = transportService;
        this.eventManager = eventManager;
        this.contactList = contactList;
        this.hostUser = hostUser;
        this.logger = logger;
    }

    public InterfaceUDP<NetworkMsgType> getTransportService(){
        return transportService;
    }

    public NetworkEventManager getEventManager() {
        return eventManager;
    }

    public ContactList getContactList() {
        return contactList;
    }

    public User getHostUser() {
        return hostUser;
    }

    public Logger getLogger() {
        return logger;
    }

    public synchronized DiscoveryState getDiscoveryState() {
        return discoveryState;
    }

    public synchronized void setDiscoveryState(DiscoveryState state){
        this.discoveryState = state;
    }
}
