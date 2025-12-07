package fr.insa.chatsystem.net.discovery.events;

import fr.insa.chatsystem.net.discovery.events.models.NetworkMsg;
import org.json.JSONObject;

public class NetworkMsgFactory {

    private NetworkMsgFactory(){}

    public static NetworkMsg fromJSONString(String jsonString){
        JSONObject json = new JSONObject(jsonString);
        return NetworkMsgRegistry.fromJSON(json);
    }
}
