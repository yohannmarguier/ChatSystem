package fr.insa.chatsystem.net.discovery.events;

import fr.insa.chatsystem.net.discovery.events.models.NetworkMsg;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.function.Function;

public class NetworkMsgRegistry {

    private static final HashMap<NetworkMsgType, Function<JSONObject, ? extends NetworkMsg>> FACTORIES_FROM_JSON =
            new HashMap<>();

    private NetworkMsgRegistry(){};

    public static <T extends NetworkMsg> void register(
            NetworkMsgType type,
            Function<JSONObject, T> creator
    ){
        FACTORIES_FROM_JSON.put(type, creator);
    }

    public static NetworkMsg fromJSON(JSONObject json){
        NetworkMsgType type = NetworkMsgType.fromJSON(json);
        Function<JSONObject, ? extends NetworkMsg> factory = FACTORIES_FROM_JSON.get(type);
        if(factory == null){
            throw new IllegalArgumentException("No creator register for type " + type);
        }
        return factory.apply(json);
    }
}
