package com.epam.edp.demo.response;

import org.json.JSONObject;

public record CommentResponse(String id, String rate, String comment, String userName, String userAvatarUrl, String date, String type, String locationId) {

    public static CommentResponse fromJSON(JSONObject object) {
        return new CommentResponse(
                object.getString("id"),
                object.getString("rate"),
                object.getString("comment"),
                object.getString("userName"),
                object.getString("userAvatarUrl"),
                object.getString("date"),
                object.getString("type"),
                object.getString("locationId")
        );
    }
}
