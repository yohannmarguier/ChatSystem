package fr.insa.chatsystem.net.discovery.events;

import fr.insa.chatsystem.net.discovery.events.models.*;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.function.Function;

public class NetworkMsgRegistry {

    private static final HashMap<NetworkMsgType, Function<JSONObject, ? extends NetworkMsg>> FACTORIES_FROM_JSON =
            new HashMap<>();

    /* Adds the Class constructor to the NetworkMsgType */
    static {
        NetworkMsgRegistry.register(NetworkMsgType.INIT_CONNECTION, ConnectionInitMsg::fromJSON);
        NetworkMsgRegistry.register(NetworkMsgType.ACCEPT_CONNECTION, AcceptanceMsg::fromJSON);
        NetworkMsgRegistry.register(NetworkMsgType.REJECT_CONNECTION , RejectionMsg::fromJSON);

        NetworkMsgRegistry.register(NetworkMsgType.INIT_DISCONNECTION, DisconnectionMsg::fromJSON);

        NetworkMsgRegistry.register(NetworkMsgType.REQUEST_PSEUDO, PseudoRequestMsg::fromJSON);
        NetworkMsgRegistry.register(NetworkMsgType.VALID_PSEUDO, ValidPseudoMsg::fromJSON);
        NetworkMsgRegistry.register(NetworkMsgType.INVALID_PSEUDO, InvalidPseudoMsg::fromJSON);
    }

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
