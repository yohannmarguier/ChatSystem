package fr.insa.chatsystem.models;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public enum DatagramMsgType implements JSONSerializable {

    INIT_CONNECTION(0, "init-connection"),
    ACCEPT_CONNECTION(1,  "accept-connection"),
    REJECT_CONNECTION(2,  "reject-connection"),
    INIT_DISCONNECTION(3,  "init-disconnection"),
    REQUEST_PSEUDO(5,  "request-pseudo"),
    VALID_PSEUDO(6, "valid-pseudo"),
    INVALID_PSEUDO(7, "invalid-pseudo"),
    ;

    private final int code;
    private final String string;

    private static final Map<Integer, DatagramMsgType> MAP = new HashMap<>();

    static {
        for (DatagramMsgType t : values()) {
            MAP.put(t.code, t);
        }
    }

    DatagramMsgType(int code, String string) {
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

    @Override
    public void copyFromJSON(JSONObject json) throws JSONException {

    }

    public static DatagramMsgType fromJSON(JSONObject json) throws JSONException {
        int code = json.getInt("type");
        DatagramMsgType t = MAP.get(code);
        if (t == null) throw new JSONException("Unknown DatagramMsgType: " + code);
        return t;
    }

    @Override
    public String toString() {
        return this.string;
    }
}
