package com.epam.edp.demo.services.profile_service.service;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.epam.edp.demo.aws_dynamodb_s3.S3ServiceAWS;
import com.epam.edp.demo.aws_dynamodb_s3.UserServiceAWS;
import com.epam.edp.demo.aws_dynamodb_s3.WaiterServiceAWS;
import com.epam.edp.demo.dto.UpdateProfile;
import com.epam.edp.demo.entity.Users;
import com.epam.edp.demo.response.ProfileResponse;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Service
public class ProfileService {

    @Autowired
    private UserServiceAWS userServiceAWS;
    @Autowired
    private WaiterServiceAWS waiterServiceAWS;
    @Autowired
    private S3ServiceAWS s3ServiceAWS;

    public Optional<Users> findByEmail(String email)
    {
        return userServiceAWS.findByEmail(email);
    }


    public ResponseEntity<Object> getProfile(String email) {
        try {
            Map<String, AttributeValue> userByEmail = userServiceAWS.getUserByEmail(email);
            Map<String, AttributeValue> person = waiterServiceAWS.getWaiterById(email);
            // Get image URL from DynamoDB
            String imageUrl = userByEmail.get("imageUrl").getS();

            // Convert to Base64 using S3Service
            String imageBase64 = s3ServiceAWS.getBase64ImageFromS3(imageUrl);

            JSONObject jsonObject = new JSONObject()
                    .put("firstName", userByEmail.get("firstName").getS())
                    .put("lastName", userByEmail.get("lastName").getS())
                    .put("email", userByEmail.get("email").getS())
                    .put("role", userByEmail.get("role").getS())
                    .put("imageBase64", imageBase64);  // Embed base64 string instead of URL

            if (person != null) {
                jsonObject.put("locationId", person.get("locationId").getS());
            }

            return ResponseEntity.ok(ProfileResponse.fromJSON(jsonObject));

        } catch (Exception e) {

            return new ResponseEntity<>(Map.of("message", e.getMessage()), HttpStatusCode.valueOf(400));
        }
    }

    public ResponseEntity<Object> updateProfile(String email, UpdateProfile updateProfile) {
        try{

            String imageUrl = s3ServiceAWS.uploadBase64Image(updateProfile.imageBase64(),email);

            userServiceAWS.updateUserInfo(email, updateProfile.firstName(), updateProfile.lastName() ,imageUrl);
            Map<String, String> responseBody = Map.of("message","User profile Updated Successfully");

            return  ResponseEntity.ok(responseBody.toString());
        }
        catch(Exception e){
            HashMap<Object, Object> hashMap = new HashMap<>() {{
                put("error", "Failed to update profile");
                put("details", e.getMessage());
            }};

            return new ResponseEntity<>(hashMap, HttpStatusCode.valueOf(400));
        }
    }
}
