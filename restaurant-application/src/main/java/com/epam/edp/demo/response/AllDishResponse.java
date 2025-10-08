package com.epam.edp.demo.response;

import org.json.JSONObject;

public record AllDishResponse(String id, String name, String previewImageUrl, String price, String state, String weight) {

    public static AllDishResponse fromJSON(JSONObject object) {
        return new AllDishResponse(
                object.getString("id"),
                object.getString("name"),
                object.getString("previewImageUrl"),
                object.getString("price"),
                object.getString("state"),
                object.getString("weight")
        );
    }
}
