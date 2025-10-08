package com.epam.edp.demo.services.feedback_service.service;

import com.epam.edp.demo.aws_dynamodb_s3.FeedbackServiceAWS;
import com.epam.edp.demo.aws_dynamodb_s3.ReservationServiceAWS;
import com.epam.edp.demo.aws_dynamodb_s3.WaiterServiceAWS;
import com.epam.edp.demo.dto.Feedback;
import com.epam.edp.demo.response.FeedbackResponse;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackServiceAWS feedbackServiceAWS;
    @Autowired
    private ReservationServiceAWS reservationServiceAWS;
    @Autowired
    private WaiterServiceAWS waiterServiceAWS;

    public ResponseEntity<Object> createFeedBack(Feedback request) {
        try{
            String rating = feedbackServiceAWS.getServiceRatingById(reservationServiceAWS.getReservationById(request.reservationId()).get("feedbackId").getS());
            String waiterEmail = feedbackServiceAWS.postFeedback(request);
            waiterServiceAWS.updateRating(waiterEmail, request.serviceRating(), rating);
            return ResponseEntity.ok(Map.of("message", "Feedback has been created or updated"));
        }catch(Exception e){
            return new ResponseEntity<>(Map.of("ErrorMessage", e.getMessage()), HttpStatusCode.valueOf(400));
        }
    }

    public ResponseEntity<Object> getFeedbackByReservationId(String reservationId) {
        try {

            if (reservationId == null || reservationId.isEmpty()) {
                return new ResponseEntity<>(new JSONObject().put("message", "Reservation Id is required").toString(), HttpStatusCode.valueOf(400));
            }

            Feedback feedback = feedbackServiceAWS.getFeedbackByReservationId(reservationId);

            JSONObject feedbackInJson = new JSONObject();
            feedbackInJson.put("serviceRating", feedback.serviceRating());
            feedbackInJson.put("serviceComment", feedback.serviceComment());
            feedbackInJson.put("cuisineRating", feedback.cuisineRating());
            feedbackInJson.put("cuisineComment", feedback.cuisineComment());

            return ResponseEntity.ok(FeedbackResponse.fromJSON(feedbackInJson));

        } catch(Exception e){

            return new ResponseEntity<>(Map.of("ErrorMessage", e.getMessage()),HttpStatusCode.valueOf(400));
        }
    }
}
