package com.epam.edp.demo.response;

import org.json.JSONObject;

public record DetailDishResponse(String id, String state, String name, String imageUrl, String price, String proteins, String dishType, String fats, String vitamins, String calories, String description, String weight, String carbohydrates) {

    public static DetailDishResponse fromJSON(JSONObject object) {
        return new DetailDishResponse(
                object.getString("id"),
                object.getString("state"),
                object.getString("name"),
                object.getString("imageUrl"),
                object.getString("price"),
                object.getString("proteins"),
                object.getString("dishType"),
                object.getString("fats"),
                object.getString("vitamins"),
                object.getString("calories"),
                object.getString("description"),
                object.getString("weight"),
                object.getString("carbonydrates")
        );
    }
}
