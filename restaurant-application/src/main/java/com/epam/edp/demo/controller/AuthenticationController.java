package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto.SignInRequest;
import com.epam.edp.demo.dto.SignInResponse;
import com.epam.edp.demo.dto.SignUpRequest;
import com.epam.edp.demo.dto.SignupResponse;
import com.epam.edp.demo.security.AuthenticationService;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {
    @Autowired
    private AuthenticationService authenticationService;

    @PostMapping("/sign-up")
    public ResponseEntity<SignupResponse> signUp(@RequestBody SignUpRequest user) throws BadRequestException {
        SignupResponse response = authenticationService.SignUp(user);
        if(response.getMessage().equals("user is already present")){
            return new ResponseEntity<>(response, HttpStatus.CONFLICT);
        }else{
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        }
    }

    @PostMapping("/sign-in")
    public ResponseEntity<SignInResponse> signIn(@RequestBody SignInRequest signInRequest) throws BadRequestException {
        return new ResponseEntity<>(authenticationService.SignIn(signInRequest),HttpStatus.OK);
    }
}
