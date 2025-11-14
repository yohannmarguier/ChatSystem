package fr.insa.chatsystem.models;

import org.json.JSONException;
import org.json.JSONObject;

public interface JSONSerializable {

    JSONObject toJSON();
    String toJSONString();
    void copyFromJSON(JSONObject json) throws JSONException;
}
