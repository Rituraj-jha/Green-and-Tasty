package com.epam.edp.demo.services.profile_service.controller;

import com.amazonaws.services.cognitoidp.model.UnauthorizedException;
import com.epam.edp.demo.dto.UpdateProfile;
import com.epam.edp.demo.entity.Users;
import com.epam.edp.demo.security.JWTService;
import com.epam.edp.demo.services.profile_service.service.ProfileService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/users/profile")
public class ProfileController {
    @Autowired
    private ProfileService profileService;

    @GetMapping
    public ResponseEntity<Object> getProfile(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = ((Users) authentication.getPrincipal()).getEmail();
        return profileService.getProfile(email);
    }

    @PutMapping
    public ResponseEntity<Object> updateProfile(@RequestBody UpdateProfile updateProfile){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = ((Users) authentication.getPrincipal()).getEmail();
        return profileService.updateProfile(email,updateProfile);
    }

}
