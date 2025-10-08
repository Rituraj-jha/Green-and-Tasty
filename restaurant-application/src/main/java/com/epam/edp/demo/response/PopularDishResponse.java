package com.epam.edp.demo.response;

import org.json.JSONObject;

public record PopularDishResponse(String name, String price, String weight, String imageUrl) {

    public static PopularDishResponse fromJSON(JSONObject object) {
        return new PopularDishResponse(
                object.getString("name"),
                object.getString("price"),
                object.getString("weight"),
                object.getString("imageUrl")
        );
    }
}
