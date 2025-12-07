package fr.insa.chatsystem.net.discovery.events;

import fr.insa.chatsystem.net.discovery.events.models.*;

import java.util.ArrayList;
import java.util.HashMap;

public class NetworkEventManager {

    HashMap<NetworkMsgType, ArrayList<NetworkListener>> listenersMap = new HashMap<>();
    ArrayList<NetworkListener> listeners;

    public void subscribe(NetworkMsgType type, NetworkListener listener){
        if(!listenersMap.get(type).contains(listener)){
            listenersMap.get(type).add(listener);
        }
    }

    public boolean unsubscribe(NetworkMsgType type, NetworkListener listener){
        return listenersMap.get(type).remove(listener);
    }


    public void notify(NetworkMsg msg){
        for(NetworkListener l : listenersMap.get(msg.getType())){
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
