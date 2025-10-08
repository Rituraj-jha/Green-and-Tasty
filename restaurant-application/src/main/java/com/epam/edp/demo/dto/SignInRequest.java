package com.epam.edp.demo.dto;

import org.json.JSONObject;

public record SignInRequest(String email, String password){
    public static SignInRequest fromJson (String jsonString){
        JSONObject json = new JSONObject(jsonString);
        String email = json.optString("email", null).toLowerCase();
        String password = json.optString("password", null);
        return new SignInRequest(email,password);
    }
}
