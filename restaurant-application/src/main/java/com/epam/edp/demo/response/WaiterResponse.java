package com.epam.edp.demo.response;

import org.json.JSONObject;

public record WaiterResponse(String waiterName, String waiterImage, String rating) {

    public static WaiterResponse fromJSON(JSONObject object) {
        return new WaiterResponse(
                object.getString("waiterName"),
                object.getString("waiterImage"),
                object.getString("rating")
        );
    }
}
