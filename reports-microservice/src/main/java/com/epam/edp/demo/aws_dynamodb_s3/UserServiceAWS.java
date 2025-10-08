package com.epam.edp.demo.aws_dynamodb_s3;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class UserServiceAWS {

    private final AmazonDynamoDB dynamoDB;

    @Value("${user_table}")
    private String usersTable;

    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Z][a-zA-Z]*$");

    @Autowired
    public UserServiceAWS(AmazonDynamoDB dynamoDB) {
        if(dynamoDB==null){
            throw new IllegalArgumentException("dynamoDB is null");
        }
        this.dynamoDB = dynamoDB;
    }

    private boolean isValidName(String name) {
        String nameRegex = "^[A-Za-z ]{1,50}$";
        return name != null && Pattern.matches(nameRegex, name);
    }

    public Map<String, AttributeValue> getUserByEmail (String email) {
        if(email==null || email.isEmpty()) {
            throw new IllegalArgumentException("email is not present");
        }
        Map<String, AttributeValue> key = new HashMap<>();
        key.put("email", new AttributeValue().withS(email));

        GetItemRequest getItemRequest = new GetItemRequest()
                .withTableName(usersTable)
                .withKey(key);

        GetItemResult result = dynamoDB.getItem(getItemRequest);
        return result.getItem();
    }

}
