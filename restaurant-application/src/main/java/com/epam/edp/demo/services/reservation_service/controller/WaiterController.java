package com.epam.edp.demo.services.reservation_service.controller;

import com.epam.edp.demo.services.reservation_service.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WaiterController {
    private final ReservationService reservationService;
    public WaiterController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }
    @GetMapping("/waiterDetails")
    public ResponseEntity<Object> getWaiterDetailsByReservation(@RequestParam String reservationId)
    {
        return reservationService.getWaiterDetailsByReservationId(reservationId);
    }
}
