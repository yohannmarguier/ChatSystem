package fr.insa.chatsystem;

import fr.insa.chatsystem.db.models.*;
import fr.insa.chatsystem.gui.api.*;
import fr.insa.chatsystem.gui.app.GuiBootstrap;
import fr.insa.chatsystem.gui.impl.SwingGuiFacade;
import fr.insa.chatsystem.net.discovery.models.ContactList;
import fr.insa.chatsystem.net.discovery.models.User;

import java.time.Instant;
import java.util.*;

public class Gui implements ContactList.Listener{

    private final AppContext appContext;
    private final GuiBootstrap bootstrap;
    private final SwingGuiFacade gui;

    private final Map<String, String> myReactions = new HashMap<>();

    private Chatroom selectedChatroom;

    private GuiNetworkEventHandler networkEventHandler;
    private GuiMessagingEventHandler messagingEventHandler;
    private AppActionDispatcher appActionDispatcher;

    public Gui(AppContext appContext) {
        this.appContext = appContext;
        this.bootstrap = new GuiBootstrap();
        this.gui = new SwingGuiFacade(bootstrap, appContext.contactList().getHostUser().getID().toString());

        appContext.networker().subscribe(networkEventHandler =  new GuiNetworkEventHandler(appContext));
        appContext.messenger().subscribe(messagingEventHandler = new GuiMessagingEventHandler(appContext, gui));
        this.appActionDispatcher = new AppActionDispatcher(appContext,gui);

        this.selectedChatroom = null;
        appContext.contactList().subscribe(this);
    }

    public void run() {
        appActionDispatcher.setActionHandler();
        gui.start();
    }


    /**
     * @param user
     */
    @Override
    public void onUserAdded(User user) {
        
        // Displays the conversation of the user
        gui.apply(new GuiUpdate.ConversationUpserted(
                new ConversationSummaryUI(
                        user.getID().toString(),
                        user.getPseudo(),
                        "PAS IMPLEMENTER",
                        Instant.now(),
                        0
                )
        ));

        // Display the green light = user connected

        gui.apply(
                new GuiUpdate.ConversationPresenceUpdated(
                        user.getID().toString(),
                        true
                )
        );
    }

    /**
     *
     */
    @Override
    public void onUserRemoved(User user) {
        // Switch the light of the user in green.
        gui.apply(
                new GuiUpdate.ConversationPresenceUpdated(
                        user.getID().toString(),
                        false
                )
        );
    }

    /**
     *
     */
    @Override
    public void onPseudoChange(User user, String oldPseudo, String newPseudo) {

    }
}
