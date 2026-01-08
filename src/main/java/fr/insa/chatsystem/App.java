package fr.insa.chatsystem;

import fr.insa.chatsystem.net.discovery.core.NetworkDiscoverer;
import fr.insa.chatsystem.net.discovery.models.ContactList;
import fr.insa.chatsystem.net.discovery.models.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.*;
import java.util.*;


public final class App {

    public static void main(String[] args) throws Exception {
        DiscoveryApp.start(args);
        //AppMessaging.run(args);
    }
}
