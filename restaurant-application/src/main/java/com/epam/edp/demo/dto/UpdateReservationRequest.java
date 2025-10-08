package com.epam.edp.demo.dto;

import org.json.JSONObject;

public record UpdateReservationRequest(String id, String locationId, String tableNumber, String date, String guestsNumber, String timeFrom, String timeTo) {

}
