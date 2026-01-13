package fr.insa.chatsystem;

import fr.insa.chatsystem.net.discovery.events.NetworkListener;


public class GuiNetworkEventHandler implements NetworkListener {

    private final AppContext appContext;

    public GuiNetworkEventHandler(AppContext appContext) {
        this.appContext = appContext;
    }

    public void onNetworkConnected() {}

    public void onNetworkDisconnected() {}

    public void onNetworkConnectionLost() {}

    public void onNetworkConnectionFailed() {}
}
