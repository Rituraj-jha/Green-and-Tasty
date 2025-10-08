package com.epam.edp.demo.services.booking_service.service;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.epam.edp.demo.aws_dynamodb_s3.*;
import com.epam.edp.demo.dto.ReservationRequest;
import com.epam.edp.demo.dto.ReservationRequestByWaiter;
import com.epam.edp.demo.dto.UpdateReservationRequest;
import com.epam.edp.demo.enums.ReservationStatus;
import com.epam.edp.demo.response.SuccessReservationResponse;
import com.epam.edp.demo.response.GetTableResponse;
import com.epam.edp.demo.response.SuccessWaiterReservation;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class BookingService {

    @Autowired
    private ReservationServiceAWS reservationServiceAWS;
    @Autowired
    private LocationServiceAWS locationServiceAWS;
    @Autowired
    private TablesServiceAWS tablesServiceAWS;
    @Autowired
    private WaiterServiceAWS waiterServiceAWS;
    @Autowired
    private UserServiceAWS userServiceAWS;

    public ResponseEntity<Object> getTables(String locationId, String date, String time, String guests) {
        try {
            reservationServiceAWS.updateReservationStatuses();

            if(LocalDate.parse(date==null ? new SimpleDateFormat("yyyy-MM-dd").format(new Date()) : date).isBefore(LocalDate.now()))
                throw new IllegalArgumentException("Can't do reservation in Past");

            if(locationId==null)
            {}
            else if(locationServiceAWS.getLocationAddress(locationId).equals("Unknown Location"))
                throw new IllegalArgumentException();


            List<Map<String, AttributeValue>> allTablesByLocationAndCapacity =
                    tablesServiceAWS.getAllTablesByLocationAndCapacity(
                            locationId,
                            guests==null ? "0" : guests
                    );

            List<JSONObject> resultTable = new ArrayList<>();

            for (var item : allTablesByLocationAndCapacity) {
                List<String> slots = tablesServiceAWS.getAllSlots(time==null ? "00:00 AM" : time);
                List<String> notAvailableSlots = tablesServiceAWS.getNotAvailableSlots(
                        item.get("tableNumber").getS(),
                        item.get("locationId").getS(),
                        date==null ?  new SimpleDateFormat("yyyy-MM-dd").format(new Date()) : date
                );
                slots.removeAll(notAvailableSlots);

                tablesServiceAWS.removePastTimeSlots(slots, date==null ?  new SimpleDateFormat("yyyy-MM-dd").format(new Date()) : date);

                resultTable.add(new JSONObject()
                        .put("locationId", item.get("locationId").getS())
                        .put("locationAddress", item.get("locationAddress").getS())
                        .put("tableNumber", item.get("tableNumber").getS())
                        .put("capacity", item.get("capacity").getS())
                        .put("availableSlots", tablesServiceAWS.getFormattedSlots(slots))
                );
            }

            return ResponseEntity.ok(resultTable.stream().map(GetTableResponse::fromJSON));

        } catch (Exception e) {

            return new ResponseEntity<>(Map.of("ErrorMessage", "Tables not found"), HttpStatusCode.valueOf(404));
        }
    }

    public ResponseEntity<Object> createReservation(ReservationRequest reservation, String email) {
        try {
            // Parse request body into DTO
            tablesServiceAWS.validTableDetails(reservation);
            List<String> allWaiterByLocationId= waiterServiceAWS.getWaiterByLocation(reservation.getLocationId());
            if(allWaiterByLocationId==null)
            {
                throw new IllegalArgumentException("No waiters available for this location");
            }
            String allotedWaiter= reservationServiceAWS.allotWaiter(reservation.getLocationId(),reservation.getDate(),reservation.getTimeFrom(),allWaiterByLocationId);
            // Create reservation and get ID
            Map<String, AttributeValue> confirmedReservation = reservationServiceAWS.createReservation(reservation,email,allotedWaiter, false);

            // Fetch location address using locationId
            String locationAddress = locationServiceAWS.getLocationAddress(reservation.getLocationId());


            // Construct response JSON
            JSONObject responseJson = new JSONObject();
            responseJson.put("id", confirmedReservation.get("id").getS());
            responseJson.put("status", ReservationStatus.RESERVED.name());
            responseJson.put("locationAddress", locationAddress);
            responseJson.put("date", reservation.getDate());
            responseJson.put("timeSlot", reservation.getTimeFrom() + " - " + reservation.getTimeTo());
            responseJson.put("preOrder", "0");
            responseJson.put("guestsNumber", reservation.getGuestsNumber());
            responseJson.put("feedbackId", confirmedReservation.get("feedbackId").getS());
            responseJson.put("tableNumber", confirmedReservation.get("tableNumber").getS());

            return ResponseEntity.ok(SuccessReservationResponse.fromJSON(responseJson));

        } catch (Exception e) {

            return new ResponseEntity<>(Map.of("error", "Reservation failed"), HttpStatusCode.valueOf(500));
        }
    }

    public ResponseEntity<Object> updateReservation(UpdateReservationRequest reservation) {
        try {

            ReservationRequest reservationRequest = new ReservationRequest(reservation.locationId(), reservation.tableNumber(), reservation.date(), reservation.guestsNumber(), reservation.timeFrom(), reservation.timeTo());
            tablesServiceAWS.validTableDetails(reservationRequest);

            // Create reservation and get ID
            Map<String, AttributeValue> confirmedReservation = reservationServiceAWS.updateReservation(reservation);

            // Fetch location address using locationId
            String locationAddress = locationServiceAWS.getLocationAddress(reservation.locationId());


            // Construct response JSON
            JSONObject responseJson = new JSONObject();
            responseJson.put("id", confirmedReservation.get("id").getS());
            responseJson.put("status", ReservationStatus.RESERVED.name());
            responseJson.put("locationAddress", locationAddress);
            responseJson.put("date", reservation.date());
            responseJson.put("timeSlot", reservation.timeFrom() + " - " + reservation.timeTo());
            responseJson.put("preOrder", confirmedReservation.get("preOrder").getS());
            responseJson.put("guestsNumber", reservation.guestsNumber());
            responseJson.put("feedbackId", confirmedReservation.get("feedbackId").getS());
            responseJson.put("tableNumber", confirmedReservation.get("tableNumber").getS());

            return ResponseEntity.ok(SuccessReservationResponse.fromJSON(responseJson));

        } catch (Exception e) {

            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatusCode.valueOf(400));
        }
    }

    public ResponseEntity<Object> createReservationByWaiter(ReservationRequestByWaiter reservationRequestByWaiter, String waiterEmail) {
        try
        {
            tablesServiceAWS.validTableDetails(new ReservationRequest(reservationRequestByWaiter.getLocationId(), reservationRequestByWaiter.getTableNumber(), reservationRequestByWaiter.getDate(), reservationRequestByWaiter.getGuestsNumber(), reservationRequestByWaiter.getTimeFrom(), reservationRequestByWaiter.getTimeTo()));
            List<String> alllWaitersByLocationId= waiterServiceAWS.getWaiterByLocation(reservationRequestByWaiter.getLocationId());
            if(alllWaitersByLocationId==null)
            {
                throw new IllegalArgumentException("No waiter available for this location");
            }
            if(!alllWaitersByLocationId.contains(waiterEmail))
            {
                throw new IllegalArgumentException("waiter is not assigned for this restaurant location");
            }

            String userEmail=reservationRequestByWaiter.getUserEmail()==null ?  waiterEmail : reservationRequestByWaiter.getUserEmail();
            String clientType=reservationRequestByWaiter.getClientType();
            if(!(clientType.equalsIgnoreCase("Customer") || clientType.equalsIgnoreCase("Visitor")))
                throw new IllegalArgumentException("Invalid clientType");

            Map<String,AttributeValue> userNameMap= userServiceAWS.getUserByEmail(userEmail);
            if(userNameMap==null)
            {
                throw new IllegalArgumentException("Customer  with this email does not exist ");
            }

            Map<String, AttributeValue> confirmedReservation = reservationServiceAWS.createReservation(new ReservationRequest( reservationRequestByWaiter.getLocationId(), reservationRequestByWaiter.getTableNumber(), reservationRequestByWaiter.getDate(), reservationRequestByWaiter.getGuestsNumber(),reservationRequestByWaiter.getTimeFrom(), reservationRequestByWaiter.getTimeTo()),userEmail,waiterEmail, true);

            String locationAddress = locationServiceAWS.getLocationAddress(reservationRequestByWaiter.getLocationId());



            // Construct response JSON
            JSONObject responseJson = new JSONObject();
            responseJson.put("id", confirmedReservation.get("id").getS());
            responseJson.put("status", ReservationStatus.RESERVED.name());
            responseJson.put("locationAddress", locationAddress);
            responseJson.put("date", reservationRequestByWaiter.getDate());
            responseJson.put("timeSlot", reservationRequestByWaiter.getTimeFrom() + " - " + reservationRequestByWaiter.getTimeTo());
            responseJson.put("preOrder", "0");
            responseJson.put("guestsNumber", reservationRequestByWaiter.getGuestsNumber());
            responseJson.put("feedbackId", confirmedReservation.get("feedbackId").getS());
            if(clientType.equalsIgnoreCase("Customer"))
            {
                responseJson.put("userInfo","Customer "+userNameMap.get("firstName").getS()+" "+userNameMap.get("lastName").getS());
            }
            else
            {
                responseJson.put("userInfo","Waiter "+userNameMap.get("firstName").getS()+" "+userNameMap.get("lastName").getS()+" (For visitor)");
            }

            return ResponseEntity.ok(SuccessWaiterReservation.fromJSON(responseJson));
        } catch (Exception e) {

            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatusCode.valueOf(400));
        }
    }
}
