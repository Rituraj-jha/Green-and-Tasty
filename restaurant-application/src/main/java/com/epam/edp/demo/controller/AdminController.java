package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto.CreateWaiterRequest;
import com.epam.edp.demo.security.AuthenticationService;
import com.epam.edp.demo.services.waiter_service.service.WaiterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users/admin")
public class AdminController {
    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private WaiterService waiterService;

    @PostMapping("create-waiter")
    public ResponseEntity<String> createWaiter(@RequestBody CreateWaiterRequest createWaiterRequest) {
        return new ResponseEntity<>(waiterService.createWaiter(createWaiterRequest), HttpStatus.CREATED);
    }

    @PutMapping("/update-waiter/{email}")
    public ResponseEntity<String> updateWaiter(@PathVariable String email) {
        return new ResponseEntity<>(waiterService.updateWaiter(email), HttpStatus.CREATED);
    }
}
