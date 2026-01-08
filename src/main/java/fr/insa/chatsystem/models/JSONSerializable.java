package fr.insa.chatsystem.models;

import org.json.JSONException;
import org.json.JSONObject;

public interface JSONSerializable {

    JSONObject toJSON();
    default String toJSONString(){
        return toJSON().toString();
    };
    void copyFromJSON(JSONObject json) throws JSONException;

}

