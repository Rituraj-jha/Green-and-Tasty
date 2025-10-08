package com.epam.edp.demo.response;

import org.json.JSONObject;

public record ReservationByIdResponse(String id, String locationId, String tableNumber, String date, String timeFrom, String timeTo, String locationAddress, String guestsNumber) {

    public static ReservationByIdResponse fromJSON(JSONObject object) {
        return new ReservationByIdResponse(
                object.getString("id"),
                object.getString("locationId"),
                object.getString("tableNumber"),
                object.getString("date"),
                object.getString("timeFrom"),
                object.getString("timeTo"),
                object.getString("locationAddress"),
                object.getString("guestsNumber")
        );
    }
}
