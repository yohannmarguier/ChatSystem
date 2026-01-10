package fr.insa.chatsystem;

import fr.insa.chatsystem.gui.api.*;
import fr.insa.chatsystem.gui.app.GuiBootstrap;
import fr.insa.chatsystem.gui.impl.SwingGuiFacade;
import fr.insa.chatsystem.net.discovery.core.DiscoveryState;
import fr.insa.chatsystem.net.discovery.core.NetworkDiscoverer;
import fr.insa.chatsystem.net.discovery.models.ContactList;
import fr.insa.chatsystem.net.discovery.models.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;
import java.net.*;
import java.time.Instant;
import java.util.*;


public final class App {

    private static final Random RNG = new Random();
    private static final Map<String, String> myReactions = new HashMap<>();
    private static javax.swing.Timer incomingTimer;
    private static int incomingSeq = 0;

    public static void main(String[] args) throws Exception {
        //DiscoveryApp.start(args);
        //AppMessaging.run(args);
        //GuiTestApp.run(args);
        GuiApp app = new GuiApp(args[0]);
        app.run(args[0]);
    }
}