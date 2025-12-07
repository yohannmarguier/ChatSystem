package fr.insa.chatsystem.net.discovery.config;

import fr.insa.chatsystem.net.discovery.core.DiscoveryContext;
import fr.insa.chatsystem.net.discovery.core.DiscoveryState;
import fr.insa.chatsystem.net.discovery.events.NetworkEventManager;
import fr.insa.chatsystem.net.discovery.events.NetworkMsgType;
import fr.insa.chatsystem.net.discovery.models.ContactList;
import fr.insa.chatsystem.net.discovery.models.User;
import fr.insa.chatsystem.net.transport.udp.controllers.InterfaceUDP;

import java.util.logging.Logger;

public class DiscoveryConfig {

    public static DiscoveryContext createDiscoveryContext(InterfaceUDP<NetworkMsgType> transportService, User hostUser, Logger logger){
        return new DiscoveryContext(DiscoveryState.DISCONNECTED, transportService, new NetworkEventManager(), ContactList.getInstance(), hostUser, logger);
    }
}
