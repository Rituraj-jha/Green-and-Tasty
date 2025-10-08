package com.epam.edp.demo.response;

import org.json.JSONObject;

public record ProfileResponse(String firstName, String lastName, String email, String role, String imageBase64) {

    public static ProfileResponse fromJSON(JSONObject object) {
        return new ProfileResponse(
                object.getString("firstName"),
                object.getString("lastName"),
                object.getString("email"),
                object.getString("role"),
                object.getString("imageBase64")
        );
    }
}
