package com.epam.edp.demo.services.cart_service.service;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.epam.edp.demo.aws_dynamodb_s3.DishServiceAWS;
import com.epam.edp.demo.aws_dynamodb_s3.LocationServiceAWS;
import com.epam.edp.demo.aws_dynamodb_s3.OrderServiceAWS;
import com.epam.edp.demo.aws_dynamodb_s3.ReservationServiceAWS;
import com.epam.edp.demo.dto.Order;
import com.epam.edp.demo.dto.ReservationRequest;
import com.epam.edp.demo.response.CartResponse;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CartService {

    @Autowired
    private ReservationServiceAWS reservationServiceAWS;
    @Autowired
    private LocationServiceAWS locationServiceAWS;
    @Autowired
    private DishServiceAWS dishServiceAWS;
    @Autowired
    private OrderServiceAWS orderServiceAWS;

    public ResponseEntity<Object> getCart(String email) {
        try {


            List<Map<String, AttributeValue>> reservationsByEmail = reservationServiceAWS.getReservationByEmail(email);
            List<JSONObject> contents = new ArrayList<>();

            for(Map<String, AttributeValue> m: reservationsByEmail)
            {
                JSONObject response = new JSONObject();
                response.put("address", locationServiceAWS.getLocationAddress(m.get("locationId").getS()));
                response.put("date",m.get("date").getS());
                response.put("dishItems", dishServiceAWS.getDishItems(orderServiceAWS.getOrderDishes(m.get("orderId").getS())));
                response.put("id",m.get("orderId").getS());
                response.put("reservationId",m.get("id").getS());
                response.put("state",Integer.parseInt(m.get("preOrder").getS())!=0 ? "SUBMITTED" : "IN PROCESS");
                response.put("timeSlot", ReservationRequest.formatTimeToAmPm(m.get("timeFrom").getS()) +" - "+ReservationRequest.formatTimeToAmPm(m.get("timeTo").getS()));
                contents.add(response);
            }


            return ResponseEntity.ok(Map.of("contents", contents.stream().map(CartResponse::fromJSON).toList()));
        } catch (Exception exception) {

            return new ResponseEntity<>(Map.of("message","Cart not available"), HttpStatusCode.valueOf(400));
        }
    }

    public ResponseEntity<Object> addToCart(Order order, String email) {
        try {

            Map<String, AttributeValue> reservation = reservationServiceAWS.getReservationById(order.reservationId());
            reservationServiceAWS.updateReservationStatusById(reservation.get("id").getS());
            try {
                if(!reservationServiceAWS.checkReservationValidForCancellation(reservation))
                    throw new IllegalArgumentException();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            Set<String> dishIds = orderServiceAWS.getOrderDishes(order.id()).stream().map(item -> item.get("dishId").getS()).collect(Collectors.toSet());

            int preOrder = orderServiceAWS.placeOrder(order.id(), order.dishItems(), dishIds);

            reservationServiceAWS.updatePreOrder(preOrder, order.reservationId());

            List<Map<String, AttributeValue>> reservationsByEmail = reservationServiceAWS.getReservationByEmail(email);
            List<JSONObject> contents = new ArrayList<>();

            for(Map<String, AttributeValue> m: reservationsByEmail)
            {
                JSONObject response = new JSONObject();
                response.put("address", order.address());
                response.put("date",order.date());
                response.put("dishItems", dishServiceAWS.getDishItems(orderServiceAWS.getOrderDishes(m.get("orderId").getS())));
                response.put("id",order.id());
                response.put("reservationId",order.reservationId());
                response.put("state",preOrder!=0 ? "SUBMITTED" : "CANCELLED");
                response.put("timeSlot", order.timeSlot());
                contents.add(response);
            }


            return ResponseEntity.ok(Map.of("content", contents.stream().map(CartResponse::fromJSON).toList()));

        } catch (Exception exception) {

            return new ResponseEntity<>(Map.of("message","Error processing order, try again"), HttpStatusCode.valueOf(400));
        }
    }

    public ResponseEntity<Object> getCartItem(String reservationId) {
        try {

            Map<String, AttributeValue> reservation = reservationServiceAWS.getReservationById(reservationId);

            JSONObject response = new JSONObject();
            response.put("address", locationServiceAWS.getLocationAddress(reservation.get("locationId").getS()));
            response.put("date", reservation.get("date").getS());
            response.put("dishItems", dishServiceAWS.getDishItems(orderServiceAWS.getOrderDishes(reservation.get("orderId").getS())));
            response.put("id", reservation.get("orderId").getS());
            response.put("reservationId", reservation.get("id").getS());
            response.put("state", Integer.parseInt(reservation.get("preOrder").getS()) != 0 ? "SUBMITTED" : "IN PROCESS");
            response.put("timeSlot", ReservationRequest.formatTimeToAmPm(reservation.get("timeFrom").getS()) + " - " + ReservationRequest.formatTimeToAmPm(reservation.get("timeTo").getS()));


            return ResponseEntity.ok(Map.of("contents", CartResponse.fromJSON(response)));

        } catch (Exception exception) {

            return new ResponseEntity<>(Map.of("message","Cart not available"), HttpStatusCode.valueOf(400));
        }
    }
}
