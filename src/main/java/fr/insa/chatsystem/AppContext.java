package fr.insa.chatsystem;

import fr.insa.chatsystem.db.api.DBFacade;
import fr.insa.chatsystem.db.models.Chatroom;
import fr.insa.chatsystem.net.discovery.core.NetworkDiscoverer;
import fr.insa.chatsystem.net.discovery.models.ContactList;
import fr.insa.chatsystem.net.messaging.api.Messenger;

import java.util.Map;

public class AppContext{

    private final NetworkDiscoverer networker;
    private final DBFacade db;
    private final Messenger messenger;
    private Chatroom selectedChatroom;
    private final Map<String, String> myReaction;
    private final ContactList contactList;

    public AppContext(NetworkDiscoverer networker,
               Messenger messenger,
               DBFacade db,
               ContactList contactList,
               Map<String, String> myReaction){
        this.networker = networker;
        this.db = db;
        this.messenger = messenger;
        this.contactList = contactList;
        this.myReaction = myReaction;
    }

    public void setSelectedChatroom(Chatroom selectedChatroom){
        this.selectedChatroom = selectedChatroom;
    }

    public NetworkDiscoverer networker() {
        return networker;
    }

    public DBFacade db() {
        return db;
    }

    public Messenger messenger() {
        return messenger;
    }

    public Chatroom selectedChatroom() {
        return selectedChatroom;
    }

    public Map<String, String> myReaction() {
        return myReaction;
    }

    public ContactList getContactList() {
        return contactList;
    }
}