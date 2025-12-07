package fr.insa.chatsystem.net.transport.udp;

import java.util.ArrayList;

/**
 * Manages the listeners of the UDP Service and their notifications
 */
public class UDPEventManager {

    /** listeners stores all the subscribe UDPListeners. */
    ArrayList<UDPListerner> listeners;

    /**
     * Instantiates the ManagerUDP.
     */
    public UDPEventManager(){
        this.listeners = new ArrayList<>();
    }

    /**
     * Subscribes a new listeners to the notification list.
     *
     * @param new_listener is the listener to subscribe.
     */
    public void subscribe(UDPListerner new_listener){
        if(listeners.contains(new_listener)){
            return;
        }
        listeners.add(new_listener);
    }

    /**
     * Unsubscribes the listener from the notification list.
     *
     * @param listener is the UDPListener to remove.
     * @return true if the listener was in the notification list else false.
     */
    public boolean unsubscribe(UDPListerner listener){
        return listeners.remove(listener);
    }

    /**
     * Notifies of a message received every subscribers.
     */
    public void notifyMsgReceived(){
        for(UDPListerner l: listeners){
            l.onMsgReceived();
        }
    }

    /**
     * Notifies of a message sent every subscribers.
     */
    public void notifyMsgSent(){
        for(UDPListerner l: listeners){
            l.onMsgSent();
        }
    }
}
