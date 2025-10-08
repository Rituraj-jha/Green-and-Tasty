package com.epam.edp.demo.response;

import org.json.JSONObject;

public record GetWaiterReservationResponse(String locationAddress, String date, String timeSlot, String preOrder, String tableNumber, String guestsNumber, String reservationId, String status, String customerName, String waiterName, String userInfo) {

    public static GetWaiterReservationResponse fromJSON(JSONObject object) {
        return new GetWaiterReservationResponse(
                object.getString("locationAddress"),
                object.getString("date"),
                object.getString("timeSlot"),
                object.getString("preOrder"),
                object.getString("tableNumber"),
                object.getString("guestsNumber"),
                object.getString("reservationId"),
                object.getString("status"),
                object.getString("customerName"),
                object.getString("waiterName"),
                object.getString("userInfo")
        );
    }
}
