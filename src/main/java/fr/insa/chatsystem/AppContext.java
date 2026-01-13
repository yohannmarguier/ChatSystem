package fr.insa.chatsystem;

import fr.insa.chatsystem.db.api.DBFacade;
import fr.insa.chatsystem.net.discovery.core.NetworkDiscoverer;
import fr.insa.chatsystem.net.discovery.models.ContactList;
import fr.insa.chatsystem.net.messaging.api.Messenger;

import java.util.Map;

record AppContext(NetworkDiscoverer networker,
                  Messenger messenger,
                  DBFacade db,
                  ContactList contactList,
                  Map<String, String> myReactions){
}