package com.epam.edp.demo.response;

import com.epam.edp.demo.dto.DishItem;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public record CartResponse(String address, String date, List<DishItem> dishItems, String id, String reservationId, String state, String timeSlot) {

    public static CartResponse fromJSON(JSONObject object) {
        JSONArray dishItems = object.getJSONArray("dishItems");
        List<JSONObject> jsonObjectList = new ArrayList<>();
        for(Object o:dishItems)
            jsonObjectList.add((JSONObject) o);
        return new CartResponse(
                object.getString("address"),
                object.getString("date"),
                jsonObjectList.stream().map(DishItem::fromJSON).toList(),
                object.getString("id"),
                object.getString("reservationId"),
                object.getString("state"),
                object.getString("timeSlot")
        );
    }
}
