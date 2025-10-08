package com.epam.edp.demo.services.location_service.service;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.epam.edp.demo.aws_dynamodb_s3.*;
import com.epam.edp.demo.dto.Location;
import com.epam.edp.demo.dto.Pageable;
import com.epam.edp.demo.dto.Sort;
import com.epam.edp.demo.response.CommentResponse;
import com.epam.edp.demo.response.ListLocationResponse;
import com.epam.edp.demo.response.PageCommentsResponse;
import com.epam.edp.demo.response.PopularDishResponse;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class LocationService {

    @Autowired
    private LocationServiceAWS locationServiceAWS;
    @Autowired
    private DishServiceAWS dishServiceAWS;
    @Autowired
    private ReservationServiceAWS reservationServiceAWS;
    @Autowired
    private FeedbackServiceAWS feedbackServiceAWS;
    @Autowired
    private UserServiceAWS userServiceAWS;
    @Autowired
    private S3ServiceAWS s3ServiceAWS;

    public ResponseEntity<Object> getAllLocations() {
        try {
            List<JSONObject> allLocations = locationServiceAWS.getAllLocations();

            return ResponseEntity.ok(allLocations.stream().map(Location::fromJSON).toList());
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("ErrorMessage", "Location not found"), HttpStatusCode.valueOf(404));
        }
    }

    public ResponseEntity<Object> getPopularDishesByLocationId(String locationId) {
        try {

            if (locationId == null) {
                return new ResponseEntity<>("{\"error\": \"Missing location ID\"}", HttpStatusCode.valueOf(400));
            }
            if(dishServiceAWS.checkLocationExists(locationId)) {
                return ResponseEntity.badRequest().body("Invalid location id provided");
            }

            List<JSONObject> specialityDishes = dishServiceAWS.getSpecialityDishes(locationId);

            return ResponseEntity.ok(specialityDishes.stream().map(PopularDishResponse::fromJSON).toList());

        } catch (Exception e) {

            return new ResponseEntity<>(Map.of("ErrorMessage", "Error fetching speciality dishes"), HttpStatusCode.valueOf(400));
        }
    }

    public ResponseEntity<Object> getFeedbacksByLocationId(String locationId, String type, Integer page, Integer size, String sorta) {
        try {

            if(locationId==null)
                throw new RuntimeException("Location Id is required");
            if(type==null)
                throw new RuntimeException("Type is required");

            page = page==null? 0 : page;
            size = size==null ? 4 : size;

            String inputSort = sorta==null ? "rate,desc" : sorta;

            if(page < 0)
                throw new IllegalArgumentException("Page Number cannot be negative");
            if(size < 0)
                throw new IllegalArgumentException("Size of page cannot be negative");

            List<Map<String, AttributeValue>> allFeedbacksByLocation = reservationServiceAWS.getAllFeedbacksByLocation(locationId);

            List<JSONObject> contents = new ArrayList<>();
            for(Map<String, AttributeValue> m: allFeedbacksByLocation)
            {
                String email = m.get("email").getS();
                String feedbackId = m.get("feedbackId").getS();

                Map<String, AttributeValue> user = userServiceAWS.getUserByEmail(email);


                JSONObject feedbacksContent = feedbackServiceAWS
                        .getFeedbacksContent(locationId, type,
                                user.get("firstName").getS() + " " + user.get("lastName").getS(),
                                s3ServiceAWS.getBase64ImageFromS3(user.get("imageUrl").getS()), feedbackId);
                if(feedbacksContent.get("rate").toString().isEmpty())
                    continue;
                contents.add(feedbacksContent);
            }
            contents = feedbackServiceAWS.getSortedFeedbacks(contents, inputSort);
            int totalElements = contents.size();
            int totalPages = (int) Math.ceil(totalElements*1.0/size);
            int numberOfElements = totalElements < size*(page+1) ? totalElements % size : size;
            if(page>=totalPages)
                throw new IllegalArgumentException("Page Number Invalid");

            Sort sort = feedbackServiceAWS.getSort(inputSort);
            Pageable pagable = feedbackServiceAWS.getPagable(page, inputSort, size);

            return ResponseEntity.ok(PageCommentsResponse.fromJSON(new JSONObject()
                    .put("totalPages", totalPages)
                    .put("totalElements", totalElements)
                    .put("size", size)
                    .put("content", contents.stream()
                            .skip(size*page)
                            .limit(numberOfElements)
                            .toList())
                    .put("number", page)
                    .put("sort", sort)
                    .put("first", page==0)
                    .put("last", page==totalPages-1)
                    .put("numberOfElements", numberOfElements)
                    .put("pageable", pagable)
                    .put("empty", true))
            );

        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("Error", e.getMessage()), HttpStatusCode.valueOf(400));
        }
    }

    public ResponseEntity<Object> getListLocations() {
        try{
            List<JSONObject> allLocationsBasedOnSelectOptions = locationServiceAWS.getAllLocationsBasedOnSelectOptions();
            return ResponseEntity.ok(allLocationsBasedOnSelectOptions.stream().map(ListLocationResponse::fromJSON).toList());
        } catch (Exception e) {

            return new ResponseEntity<>(Map.of("errorMessage" , "Location not found"), HttpStatusCode.valueOf(400));
        }
    }
}
