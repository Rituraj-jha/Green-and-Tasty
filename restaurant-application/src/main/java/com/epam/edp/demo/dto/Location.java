package com.epam.edp.demo.dto;

import org.json.JSONObject;

public record Location(String id , String address
        , String description , String totalCapacity , String averageOccupancy ,
                       String imageUrl, String rating) {

    public static Location fromJSON(JSONObject object) {
        return new Location(
                object.getString("id"),
                object.getString("address"),
                object.getString("description"),
                object.getString("totalCapacity"),
                object.getString("averageOccupancy"),
                object.getString("imageUrl"),
                object.getString("rating")
        );
    }
}