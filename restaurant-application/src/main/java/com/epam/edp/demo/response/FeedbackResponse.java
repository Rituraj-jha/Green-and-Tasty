package com.epam.edp.demo.response;

import org.json.JSONObject;

public record FeedbackResponse(String serviceRating, String serviceComment, String cuisineRating, String cuisineComment) {

    public static FeedbackResponse fromJSON(JSONObject object) {
        return new FeedbackResponse(
                object.getString("serviceRating"),
                object.getString("serviceComment"),
                object.getString("cuisineRating"),
                object.getString("cuisineComment")
        );
    }
}
