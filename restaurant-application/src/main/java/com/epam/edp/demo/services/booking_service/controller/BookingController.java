package com.epam.edp.demo.services.booking_service.controller;

import com.epam.edp.demo.dto.ReservationRequest;
import com.epam.edp.demo.dto.ReservationRequestByWaiter;
import com.epam.edp.demo.dto.UpdateReservationRequest;
import com.epam.edp.demo.entity.Users;
import com.epam.edp.demo.services.booking_service.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @GetMapping("tables")
    public ResponseEntity<Object> getTables(@RequestParam(required = false) String locationId, @RequestParam(required = false) String date, @RequestParam(required = false) String time, @RequestParam(required = false) String guests) {
        return bookingService.getTables(locationId, date, time, guests);
    }

    @PostMapping("client")
    public ResponseEntity<Object> createReservation(@RequestBody ReservationRequest reservation) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = ((Users) authentication.getPrincipal()).getEmail();
        return bookingService.createReservation(reservation,email);
    }

    @PutMapping("client")
    public ResponseEntity<Object> updateReservation(@RequestBody UpdateReservationRequest reservation) {
        return bookingService.updateReservation(reservation);
    }

    @PostMapping("waiter")
    public ResponseEntity<Object> createReservationByWaiter(@RequestBody ReservationRequestByWaiter requestByWaiter) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String waiterEmail = ((Users) authentication.getPrincipal()).getEmail();
        return bookingService.createReservationByWaiter(requestByWaiter,waiterEmail);
    }
}
