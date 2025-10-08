package com.epam.edp.demo.dto;

import org.json.JSONObject;

public record DishItem(String dishId, String dishImageUrl, String dishName, String dishPrice, String dishQuantity) {

    public static DishItem fromJSON(JSONObject object) {
        return new DishItem(
                object.getString("dishId"),
                object.getString("dishImageUrl"),
                object.getString("dishName"),
                object.getString("dishPrice"),
                object.getString("dishQuantity")
        );
    }
}
