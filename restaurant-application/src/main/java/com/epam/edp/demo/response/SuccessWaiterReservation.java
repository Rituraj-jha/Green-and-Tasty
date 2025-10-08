package com.epam.edp.demo.response;

import org.json.JSONObject;

public record SuccessWaiterReservation(String id, String status, String locationAddress, String date, String timeSlot, String preOrder, String guestsNumber, String feedbackId, String userInfo) {

    public static SuccessWaiterReservation fromJSON(JSONObject object) {
        return new SuccessWaiterReservation(
                object.getString("id"),
                object.getString("status"),
                object.getString("locationAddress"),
                object.getString("date"),
                object.getString("timeSlot"),
                object.getString("preOrder"),
                object.getString("guestsNumber"),
                object.getString("feedbackId"),
                object.getString("userInfo")
        );
    }
}
