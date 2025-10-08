package com.epam.edp.demo.dto;

import java.util.Objects;

public final class ReservationRequestByWaiter {

    private final String locationId;
    private final String tableNumber;
    private final String date;
    private final String guestsNumber;
    private final String timeFrom;
    private final String timeTo;
    private final String userEmail;
    private final String clientType;

    public ReservationRequestByWaiter(
                                      String locationId,
                                      String tableNumber,
                                      String date,
                                      String guestsNumber,
                                      String timeFrom,
                                      String timeTo,
                                      String userEmail,
                                      String clientType) {

        this.locationId = locationId;
        this.tableNumber = tableNumber;
        this.date = date;
        this.guestsNumber = guestsNumber;
        this.timeFrom = timeFrom;
        this.timeTo = timeTo;
        this.userEmail = userEmail;
        this.clientType = clientType;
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

    public String getUserEmail() {
        return userEmail;
    }

    public String getClientType() {
        return clientType;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (ReservationRequestByWaiter) obj;
        return
                Objects.equals(this.locationId, that.locationId) &&
                Objects.equals(this.tableNumber, that.tableNumber) &&
                Objects.equals(this.date, that.date) &&
                Objects.equals(this.guestsNumber, that.guestsNumber) &&
                Objects.equals(this.timeFrom, that.timeFrom) &&
                Objects.equals(this.timeTo, that.timeTo) &&
                Objects.equals(this.userEmail, that.userEmail) &&
                Objects.equals(this.clientType, that.clientType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(locationId, tableNumber, date, guestsNumber, timeFrom, timeTo, userEmail, clientType);
    }

    @Override
    public String toString() {
        return "ReservationRequestByWaiter[" +
                "locationId=" + locationId + ", " +
                "tableNumber=" + tableNumber + ", " +
                "date=" + date + ", " +
                "guestsNumber=" + guestsNumber + ", " +
                "timeFrom=" + timeFrom + ", " +
                "timeTo=" + timeTo + ", " +
                "userEmail=" + userEmail + ", " +
                "clientType=" + clientType + ']';
    }

}
