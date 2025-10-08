package com.epam.edp.demo.services.reservation_service.service;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.epam.edp.demo.aws_dynamodb_s3.*;
import com.epam.edp.demo.dto.ReservationRequest;
import com.epam.edp.demo.response.*;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class ReservationService {

    @Autowired
    private ReservationServiceAWS reservationServiceAWS;
    @Autowired
    private LocationServiceAWS locationServiceAWS;
    @Autowired
    private UserServiceAWS userServiceAWS;
    @Autowired
    private WaiterServiceAWS waiterServiceAWS;
    @Autowired
    private DishServiceAWS dishServiceAWS;
    @Autowired
    private OrderServiceAWS orderServiceAWS;
    @Autowired
    private S3ServiceAWS s3ServiceAWS;

    public ResponseEntity<Object> getAllReservations(String email) {
        try{
            reservationServiceAWS.updateReservationStatuses();
            List<Map<String, AttributeValue>> reservations = reservationServiceAWS.getReservations(email);
            Collection<JSONObject> list = reservations.stream()
                    .map(item -> new JSONObject()
                            .put("id", item.get("id").getS())
                            .put("status", item.get("status").getS())
                            .put("locationAddress", locationServiceAWS.getLocationAddress(item.get("locationId").getS()))
                            .put("date", item.get("date").getS())
                            .put("timeSlot", ReservationRequest.formatTimeToAmPm(item.get("timeFrom").getS())+" - "+  ReservationRequest.formatTimeToAmPm(item.get("timeTo").getS()))
                            .put("preOrder", item.get("preOrder").getS())
                            .put("guestsNumber", item.get("guestsNumber").getS())
                            .put("feedbackId", item.get("feedbackId").getS())
                            .put("tableNumber", item.get("tableNumber").getS())
                            .put("waiter", userServiceAWS.getUserByEmail(item.get("waiterEmail").getS()).get("firstName").getS()+" "+ userServiceAWS.getUserByEmail(item.get("waiterEmail").getS()).get("lastName").getS())
                    ).toList();
            return ResponseEntity.ok(list.stream().map(SuccessReservationResponse::fromJSON).toList());
        }catch(Exception e){

            return new ResponseEntity<>(Map.of("ErrorMessage", "Reservation not found"), HttpStatusCode.valueOf(400));
        }
    }

    public ResponseEntity<Object> getReservationById(String id) {
        try {

            Map<String, AttributeValue> reservation = reservationServiceAWS.getReservationById(id);

            return ResponseEntity.ok(ReservationByIdResponse.fromJSON(new JSONObject()
                    .put("id", reservation.get("id").getS())
                    .put("locationId", reservation.get("locationId").getS())
                    .put("tableNumber", reservation.get("tableNumber").getS())
                    .put("date", reservation.get("date").getS())
                    .put("timeFrom", ReservationRequest.formatTimeToAmPm(reservation.get("timeFrom").getS()))
                    .put("timeTo", ReservationRequest.formatTimeToAmPm(reservation.get("timeTo").getS()))
                    .put("locationAddress", locationServiceAWS.getLocationAddress(reservation.get("locationId").getS()))
                    .put("guestsNumber", reservation.get("guestsNumber").getS()))
            );

        } catch (Exception e) {

            return new ResponseEntity<>(Map.of("error", e.getMessage()),HttpStatusCode.valueOf(400));
        }
    }

    public ResponseEntity<Object> deleteReservationById(String id) {

        if (id == null || id.isEmpty()) {
            return new ResponseEntity<>(new JSONObject().put("ErrorMessage", "Reservation ID is required").toString(), HttpStatusCode.valueOf(400));
        }
        try{
            reservationServiceAWS.deleteReservationbyId(id);
            return ResponseEntity.ok().build();
        }catch(Exception e){

            return new ResponseEntity<>(Map.of("ErrorMessage", e.getMessage()), HttpStatusCode.valueOf(400));
        }
    }

    public ResponseEntity<Object> getReservationOfWaiter(String waiterEmail, String date, String timeFrom, String tableNumber) {
        try
        {
            List<String> waiters= waiterServiceAWS.getWaiters();
            if(!waiters.contains(waiterEmail))
            {
                return new ResponseEntity<>(Map.of("ErrorMessage","The logged in user is not a waiter"), HttpStatusCode.valueOf(400));

            }

            List<Map<String, AttributeValue>> waiterReservation= reservationServiceAWS.getReservationsOfWaiter(waiterEmail,date==null ? new SimpleDateFormat("yyyy-MM-dd").format(new Date()) : date, timeFrom==null ?  "Any time" : timeFrom, tableNumber==null ?  "Any table" : tableNumber);
            Collection<JSONObject> list=
                    waiterReservation
                            .stream()
                            .map(item->new JSONObject()
                                    .put("locationAddress", locationServiceAWS.getLocationAddress(item.get("locationId").getS()))
                                    .put("date",item.get("date").getS())
                                    .put("timeSlot",ReservationRequest.formatTimeToAmPm(item.get("timeFrom").getS())+" - "+ReservationRequest.formatTimeToAmPm(item.get("timeTo").getS()))
                                    .put("preOrder",item.get("preOrder").getS())
                                    .put("tableNumber", item.get("tableNumber").getS())
                                    .put("guestsNumber",item.get("guestsNumber").getS())
                                    .put("reservationId", item.get("id").getS())
                                    .put("status", item.get("status").getS())
                                    .put("customerName", "Customer "+ userServiceAWS.getUserByEmail(item.get("email").getS()).get("firstName").getS()+" "+ userServiceAWS.getUserByEmail(item.get("email").getS()).get("lastName").getS())
                                    .put("waiterName", "Waiter "+ userServiceAWS.getUserByEmail(waiterEmail).get("firstName").getS()+" "+ userServiceAWS.getUserByEmail(waiterEmail).get("lastName").getS())
                                    .put("userInfo", !item.get("byWaiter").getBOOL() ?
                                            "Customer "+ userServiceAWS.getUserByEmail(item.get("email").getS()).get("firstName").getS()+" "+ userServiceAWS.getUserByEmail(item.get("email").getS()).get("lastName").getS()
                                            : item.get("email").getS().equalsIgnoreCase(waiterEmail) ?
                                            "Waiter "+ userServiceAWS.getUserByEmail(waiterEmail).get("firstName").getS()+" "+ userServiceAWS.getUserByEmail(waiterEmail).get("lastName").getS()+ " (For visitor)"
                                            : "Waiter "+ userServiceAWS.getUserByEmail(waiterEmail).get("firstName").getS()+" "+ userServiceAWS.getUserByEmail(waiterEmail).get("lastName").getS()+"( Customer "+ userServiceAWS.getUserByEmail(item.get("email").getS()).get("firstName").getS()+" "+ userServiceAWS.getUserByEmail(item.get("email").getS()).get("lastName").getS()+" )")

                            )
                            .toList();
            return ResponseEntity.ok(list.stream().map(GetWaiterReservationResponse::fromJSON).toList());

        }
        catch (Exception e)
        {
            return new ResponseEntity<>(Map.of("error message","Some error in getting reservations"), HttpStatusCode.valueOf(400));
        }
    }

    public ResponseEntity<Object> getAvailableDishes(String id, String email, String dishType, String sort) {
        try{

            Map<String, AttributeValue> reservation = reservationServiceAWS.getReservationById(id);
            reservationServiceAWS.updateReservationStatusById(reservation.get("id").getS());
            String role = userServiceAWS.getUserByEmail(email).get("role").getS();
            try {
                if(role.equalsIgnoreCase("customer") && !reservationServiceAWS.checkReservationValidForCancellation(reservation))
                    throw new IllegalArgumentException("Cannot preorder past");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            reservationServiceAWS.putOrderId(reservation.get("id").getS());

            dishType = dishType==null ? "" : dishType;
            if(!dishType.isEmpty()) {
                dishServiceAWS.checkDishType(dishType);
            }
            String[] sortTypes = sort==null ? "popularity,desc".split(",") : sort.split(",");

            if(sortTypes.length > 2) throw new IllegalArgumentException("Invalid sort query provided");
            String sortType = sortTypes[0];

            String sortOrder = sortTypes[1];

            String location = reservation.get("locationId").getS();

            List<JSONObject> dishesAtALocation = dishServiceAWS.getDishesAtALocation(location, dishType, sortType, sortOrder);

            return ResponseEntity.ok(Map.of("content",dishesAtALocation.stream().map(AllDishResponse::fromJSON).toList()));
        } catch (RuntimeException e) {

            return new ResponseEntity<>(Map.of("error","Not dishes available at this moment"), HttpStatusCode.valueOf(400));

        }
    }

    public ResponseEntity<Object> addDishToCart(String id, String dishId) {
        try {

            Map<String, AttributeValue> reservation = reservationServiceAWS.getReservationById(id);
            reservationServiceAWS.updateReservationStatusById(reservation.get("id").getS());
            try {
                if(!reservationServiceAWS.checkReservationValidForCancellation(reservation))
                    throw new IllegalArgumentException();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            String orderId = reservation.get("orderId").getS();

            orderServiceAWS.addOrderToCart(orderId, dishId);

            return ResponseEntity.ok(Map.of("message", "Dish has been placed to cart"));
        } catch (Exception e) {

            return new ResponseEntity<>(Map.of("message", "Dish Not added or already present"), HttpStatusCode.valueOf(400));
        }
    }

    public ResponseEntity<Object> getWaiterDetailsByReservationId(String reservationId) {
        try
        {
            Map<String, AttributeValue> waiterDetailsByReservationId = waiterServiceAWS.getWaiterDetailsByReservationId(reservationId);
            Map<String, AttributeValue> waiter = userServiceAWS.getUserByEmail(waiterDetailsByReservationId.get("email").getS());
            JSONObject jsonResponse=new JSONObject();
            jsonResponse.put("waiterName", waiter.get("firstName").getS()+" "+ waiter.get("lastName").getS());
            jsonResponse.put("waiterImage", s3ServiceAWS.getBase64ImageFromS3(waiter.get("imageUrl").getS()));
            double rating=   Double.parseDouble(waiterDetailsByReservationId.get("totalRating").getN())/Double.parseDouble(waiterDetailsByReservationId.get("orderProcessed").getN());


            jsonResponse.put("rating",String.valueOf(new DecimalFormat("#.00").format(rating)));
            return ResponseEntity.ok(WaiterResponse.fromJSON(jsonResponse));
        }
        catch (Exception e)
        {
            return new ResponseEntity<>(Map.of("error",e.getMessage()),HttpStatusCode.valueOf(400));
        }
    }
}
