package com.epam.edp.demo.response;

import org.json.JSONObject;

public record ListLocationResponse(String id, String address) {

    public static ListLocationResponse fromJSON(JSONObject object) {
        return new ListLocationResponse(
                object.getString("id"),
                object.getString("address")
        );
    }
}
