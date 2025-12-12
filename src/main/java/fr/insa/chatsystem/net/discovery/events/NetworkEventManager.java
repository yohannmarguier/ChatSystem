package fr.insa.chatsystem.net.discovery.events;

import fr.insa.chatsystem.net.discovery.events.models.*;

import java.util.ArrayList;
import java.util.HashMap;

public class NetworkEventManager {

    HashMap<NetworkMsgType, ArrayList<NetworkListener>> listenersMap = new HashMap<>();
    ArrayList<NetworkListener> listeners = new ArrayList<>();

    public void subscribe(NetworkListener listener){
        if(!listeners.contains(listener)){
            listeners.add(listener);
        }
    }

    public boolean unsubscribe(NetworkListener listener){
        return listeners.remove(listener);
    }


    public void notify(NetworkMsg msg){
        for(NetworkListener l : listeners){
            switch (msg) {
                case ConnectionInitMsg e -> l.onConnectionRequest(e);
                case DisconnectionMsg e -> l.onDisconnection(e);
                case PseudoRequestMsg e-> l.onPseudoChangeRequest(e);
                case AcceptanceMsg e-> l.onConnectionAcceptance(e);
                case RejectionMsg e -> l.onConnectionRejection(e);
                case ValidPseudoMsg e-> l.onValidPseudo(e);
                case InvalidPseudoMsg e-> l.onInvalidPseudo(e);
            }
        }
    }

}
