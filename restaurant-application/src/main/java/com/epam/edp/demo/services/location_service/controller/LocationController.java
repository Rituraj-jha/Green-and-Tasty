package com.epam.edp.demo.services.location_service.controller;

import com.epam.edp.demo.services.location_service.service.LocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("locations")
public class LocationController {

    @Autowired
    private LocationService locationService;

    @GetMapping
    public ResponseEntity<Object> getAllLocations(){return locationService.getAllLocations();}

    @GetMapping("{id}/speciality-dishes")
    public ResponseEntity<Object> getPopularDishesByLocationId(@PathVariable String id) {
        return locationService.getPopularDishesByLocationId(id);
    }

    @GetMapping("{id}/feedbacks")
    public ResponseEntity<Object> getFeedbacksByLocationId(@PathVariable String id, @RequestParam String type, @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size, @RequestParam(required = false) String sort) {
        return locationService.getFeedbacksByLocationId(id, type, page, size, sort);
    }

    @GetMapping("select-options")
    public ResponseEntity<Object> getListLocations() {
        return locationService.getListLocations();
    }
}
