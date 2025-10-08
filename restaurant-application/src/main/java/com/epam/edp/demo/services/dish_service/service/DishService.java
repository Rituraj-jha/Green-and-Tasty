package com.epam.edp.demo.services.dish_service.service;

import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.epam.edp.demo.aws_dynamodb_s3.DishServiceAWS;
import com.epam.edp.demo.response.AllDishResponse;
import com.epam.edp.demo.response.DetailDishResponse;
import com.epam.edp.demo.response.PopularDishResponse;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class DishService {

    @Autowired
    private DishServiceAWS dishServiceAWS;

    public ResponseEntity<Object> getPopularDishes() {
        try {
            return ResponseEntity.ok(dishServiceAWS.getPopularDishes().stream().map(PopularDishResponse::fromJSON).toList());
        }
        catch (Exception e) {
            return new ResponseEntity<>(Map.of("message", e.getMessage()), HttpStatusCode.valueOf(400));
        }
    }

    public ResponseEntity<Object> getAllDishes(String dishType, String sort) {
        try{
            dishType = dishType==null ? "" : dishType;
            if(!dishType.isEmpty()) {
                dishServiceAWS.checkDishType(dishType);
            }
            String[] sortTypes = sort==null ? "popularity,desc".split(",") : sort.split(",") ;

            if(sortTypes.length > 2) throw new IllegalArgumentException("Invalid sort query provided");
            String sortType = sortTypes[0];

            String sortOrder = sortTypes[1];
//            if(!sortOrder.isEmpty() || !sortOrder.equals("asc") || !sortOrder.equals("desc")) throw new IllegalArgumentException("Not a proper sort order");
            List<JSONObject> dishes = dishServiceAWS.getAllDishesByTypeAndSort(dishType, sortType, sortOrder);
            return ResponseEntity.ok(Map.of("content", dishes.stream().map(AllDishResponse::fromJSON).toList()));
        } catch (RuntimeException e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatusCode.valueOf(400));
        }
    }

    public ResponseEntity<Object> getDishById(String dishId) {
        try {
            Map<String, AttributeValue> dish = dishServiceAWS.getDishById(dishId);

            if(dish == null)
                throw new RuntimeException("There is no dish with the corresponding id");


            return ResponseEntity.ok(DetailDishResponse.fromJSON(new JSONObject()
                    .put("carbohydrates", dish.get("carbohydrates").getS())
                    .put("weight", dish.get("weight").getS())
                    .put("description", dish.get("description").getS())
                    .put("calories", dish.get("calories").getS())
                    .put("vitamins", dish.get("vitamins").getS())
                    .put("fats", dish.get("fats").getS())
                    .put("dishType", dish.get("dishType").getS())
                    .put("proteins", dish.get("proteins").getS())
                    .put("price", dish.get("price").getS())
                    .put("imageUrl", dish.get("imageUrl").getS())
                    .put("name", dish.get("name").getS())
                    .put("state", dishServiceAWS.getDishStateFromOverallStock(dishId))
                    .put("id", dish.get("id").getS())));

        } catch (Exception e) {

            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatusCode.valueOf(400));
        }
    }
}
