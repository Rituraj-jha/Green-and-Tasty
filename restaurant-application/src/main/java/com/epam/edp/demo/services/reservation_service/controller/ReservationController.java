package com.epam.edp.demo.services.reservation_service.controller;

import com.epam.edp.demo.entity.Users;
import com.epam.edp.demo.services.reservation_service.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/reservations")
public class ReservationController {
    private final ReservationService reservationService;
    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getReservationById(@PathVariable("id") String id) {
        return reservationService.getReservationById(id);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteReservationById(@PathVariable("id") String id) {
        return reservationService.deleteReservationById(id);
    }
    @GetMapping
    public ResponseEntity<Object> getAllReservationsForCustomer()
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = ((Users) authentication.getPrincipal()).getEmail();
        return reservationService.getAllReservations(email);
    }
    @GetMapping("/waiter")
    public ResponseEntity<Object> getAllReservationsForWaiter(@RequestParam(required = false) String date,
                                                             @RequestParam(required = false) String timeFrom,
                                                             @RequestParam(required = false) String tableNumber)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String waiterEmail = ((Users) authentication.getPrincipal()).getEmail();
        return reservationService.getReservationOfWaiter(waiterEmail,date,timeFrom,tableNumber);
    }
    @GetMapping("/{id}/available-dishes")
    public ResponseEntity<Object> getAvailableDishesOfReservation(@PathVariable("id") String reservationId,
                                                                 @RequestParam(required = false) String dishType,
                                                                 @RequestParam(required = false) String sort)
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = ((Users) authentication.getPrincipal()).getEmail();
        return reservationService.getAvailableDishes(reservationId,email,dishType,sort);
    }
    @PostMapping("/{id}/order/{dishId}")
    public ResponseEntity<Object> addDishToCart(@PathVariable("id") String reservationId,
                                                @PathVariable("dishId") String dishId)
    {
        return reservationService.addDishToCart(reservationId,dishId);
    }
}
