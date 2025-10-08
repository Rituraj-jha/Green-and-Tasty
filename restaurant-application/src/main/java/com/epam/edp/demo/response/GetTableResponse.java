package com.epam.edp.demo.response;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public record GetTableResponse(String locationId, String locationAddress, String tableNumber, String capacity, List<String> availableSlots) {

    public static GetTableResponse fromJSON(JSONObject object) {
        JSONArray availableSlots = object.getJSONArray("availableSlots");
        List<String> slots = new ArrayList<>();
        for(Object o: availableSlots)
            slots.add((String) o);

        return new GetTableResponse(
                object.getString("locationId"),
                object.getString("locationAddress"),
                object.getString("tableNumber"),
                object.getString("capacity"),
                slots
        );
    }
}
