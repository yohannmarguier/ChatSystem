package fr.insa.chatsystem.net.transport.udp;

import java.net.DatagramPacket;
import java.util.ArrayList;

/**
 * Manages the listeners of the UDP Service and their notifications
 */
public class UDPEventManager {

    /*-------------------------------------------------SINGLETON------------------------------------------------------*/

    /** this is the singleton of the class */
    private final static UDPEventManager INSTANCE = new UDPEventManager();

    public static UDPEventManager getInstance(){
        return INSTANCE;
    }

    /*-------------------------------------------------EVENTS-METHODS-------------------------------------------------*/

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
    public void notifyMsgReceived(DatagramPacket msg){
        for(UDPListerner l: listeners){
            l.onMsgReceived(msg);
        }
    }

    /**
     * Notifies of a message sent every subscribers.
     */
    public void notifyMsgSent(DatagramPacket msg){
        for(UDPListerner l: listeners){
            l.onMsgSent(msg);
        }
    }
}
