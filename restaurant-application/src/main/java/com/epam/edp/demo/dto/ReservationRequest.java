package com.epam.edp.demo.dto;

import org.json.JSONObject;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class ReservationRequest {

    private String locationId;
    private String tableNumber;  // ✅ Changed to String (as received in JSON)
    private String date;
    private String guestsNumber;  // ✅ Changed to String (as received in JSON)
    private String timeFrom;
    private String timeTo;

    private ReservationRequest(){}

    public ReservationRequest(String locationId, String tableNumber, String date, String guestsNumber, String timeFrom, String timeTo) {

        this.locationId = locationId;
        this.tableNumber = tableNumber;
        this.date = date;
        this.guestsNumber = guestsNumber;
        this.timeFrom = timeFrom;
        this.timeTo = timeTo;
    }


    public String getLocationId() {
        return locationId;
    }

    public String getTableNumber() {
        return tableNumber;
    }

    public String getDate() {
        return date;
    }

    public String getGuestsNumber() {
        return guestsNumber;
    }

    public String getTimeFrom() {
        return timeFrom;
    }

    public String getTimeTo() {
        return timeTo;
    }

    public static ReservationRequest fromJson(String json) {
        JSONObject obj = new JSONObject(json);
        ReservationRequest request = new ReservationRequest();
        request.locationId = obj.getString("locationId");
        request.tableNumber = obj.getString("tableNumber");  // Accepting tableNumber as String
        request.date = obj.getString("date");
        request.guestsNumber = obj.getString("guestsNumber");  // Accepting guestsNumber as String
        request.timeFrom = obj.getString("timeFrom");
        request.timeTo = obj.getString("timeTo");

        return request;
    }

    public static String formatTimeTo24hr(String time) {

        time = time.toUpperCase();

        DateTimeFormatter inputFormat = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
        DateTimeFormatter outputFormat = DateTimeFormatter.ofPattern("HH:mm");

        return LocalTime.parse(time, inputFormat).format(outputFormat);
    }

    public static String formatTimeToAmPm(String time) {

        DateTimeFormatter outputFormat = DateTimeFormatter.ofPattern("h:mm a");
        DateTimeFormatter  inputFormat = DateTimeFormatter.ofPattern("HH:mm");

        return LocalTime.parse(time, inputFormat).format(outputFormat);
    }
}
