package com.epam.edp.demo.services.cart_service.controller;

import com.epam.edp.demo.dto.Order;
import com.epam.edp.demo.entity.Users;
import com.epam.edp.demo.services.cart_service.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
public class CartController {
    @Autowired
    private CartService cartService;

    @GetMapping
    public ResponseEntity<Object> getCart(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = ((Users) authentication.getPrincipal()).getEmail();
        return cartService.getCart(email);
    }

    @PutMapping
    public ResponseEntity<Object> addToCart(@RequestBody Order order){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = ((Users) authentication.getPrincipal()).getEmail();
        return cartService.addToCart(order, email);
    }

    @GetMapping("/{reservationId}")
    public ResponseEntity<Object> getCartItem(@PathVariable String reservationId){
        return cartService.getCartItem(reservationId);
    }

}
