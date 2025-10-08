package com.epam.edp.demo.services.waiter_service.service;

import com.epam.edp.demo.aws_dynamodb_s3.WaiterServiceAWS;
import com.epam.edp.demo.dto.CreateWaiterRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class WaiterService {
    @Autowired
    private WaiterServiceAWS waiterServiceAWS;

    public String createWaiter(CreateWaiterRequest createWaiterRequest){
        waiterServiceAWS.createWaiter(createWaiterRequest);
        return "Waiter Created Successfully";
    }

    public String updateWaiter(String email){
        waiterServiceAWS.updateRating(email , "9" , "9");
        return "waiter updated successfully";
    }
}
