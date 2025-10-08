package com.epam.edp.demo.response;

import org.json.JSONObject;

public record SuccessReservationResponse(String id, String status, String locationAddress, String date, String timeSlot, String preOrder, String guestsNumber, String feedbackId, String tableNumber, String waiter) {

    public static SuccessReservationResponse fromJSON(JSONObject object) {
        return new SuccessReservationResponse(
                object.getString("id"),
                object.getString("status"),
                object.getString("locationAddress"),
                object.getString("date"),
                object.getString("timeSlot"),
                object.getString("preOrder"),
                object.getString("guestsNumber"),
                object.getString("feedbackId"),
                object.getString("tableNumber"),
                object.optString("waiter", null)
        );
    }
}
