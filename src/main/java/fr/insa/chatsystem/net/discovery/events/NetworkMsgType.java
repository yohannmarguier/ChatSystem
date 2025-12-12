package fr.insa.chatsystem.net.discovery.events;

import fr.insa.chatsystem.net.JSONSerializable;
import fr.insa.chatsystem.net.transport.message.IMsgType;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Enumerates every NetworkMsg types the NetworkDiscovery. It provides methods for JSON serialization.
 */
public enum NetworkMsgType implements IMsgType, JSONSerializable {

    /** Asks for initializing a connection */
    INIT_CONNECTION(0, "init-connection"),

    /** Accepts the connection request */
    ACCEPT_CONNECTION(1,  "accept-connection"),

    /** Rejects the connection request*/
    REJECT_CONNECTION(2,  "reject-connection"),

    /** Prevents for the disconnection of the User*/
    INIT_DISCONNECTION(3,  "init-disconnection"),

    /** Requests a new Pseudo in the Network*/
    REQUEST_PSEUDO(5,  "request-pseudo"),

    /** Accepts the pseudo change request*/
    VALID_PSEUDO(6, "valid-pseudo"),

    /** Refuses the pseudo change request*/
    INVALID_PSEUDO(7, "invalid-pseudo"),
    ;

    /** is the unique code that represents the type*/
    private final int code;
    /** is the label of type*/
    private final String string;

    private static final Map<String, NetworkMsgType> MAP = new HashMap<>();

    static {
        for (NetworkMsgType t : values()) {
            MAP.put(t.string, t);
        }
    }

    NetworkMsgType(int code, String string) {
        this.code = code;
        this.string = string;
    }

    @Override
    public JSONObject toJSON() {
        return new JSONObject().put("type", this.code);
    }

    @Override
    public String toJSONString() {
        return toJSON().toString();
    }


    public static NetworkMsgType fromJSON(JSONObject json) throws JSONException {
        String str = json.getString("type");
        NetworkMsgType t = MAP.get(str);
        if (t == null) throw new JSONException("Unknown DatagramMsgType: " + str);
        return t;
    }

    @Override
    public String toString() {
        return this.string;
    }

    @Override
    public String getLabel() {
        return this.string;
    }
}
