package com.epam.edp.demo.services.dish_service.controller;

import com.epam.edp.demo.services.dish_service.service.DishService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("dishes")
public class DishController {

    @Autowired
    private DishService dishService;

    @GetMapping("popular")
    public ResponseEntity<Object> getPopularDishes() {
        return dishService.getPopularDishes();
    }

    @GetMapping
    public ResponseEntity<Object> getAllDishes(@RequestParam(required = false) String dishType, @RequestParam(required = false) String sort) {
        return dishService.getAllDishes(dishType,sort);
    }

    @GetMapping("{id}")
    public ResponseEntity<Object> getDishById(@PathVariable String id) {
        return dishService.getDishById(id);
    }

}
