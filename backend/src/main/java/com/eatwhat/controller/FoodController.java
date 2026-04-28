package com.eatwhat.controller;

import com.eatwhat.common.Result;
import com.eatwhat.entity.Food;
import com.eatwhat.entity.History;
import com.eatwhat.service.FoodService;
import com.eatwhat.service.HistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/food")
public class FoodController {

    @Autowired
    private FoodService foodService;

    @Autowired
    private HistoryService historyService;

    @GetMapping("/list")
    public Result<List<Food>> getAllFoods() {
        return foodService.getAllFoods();
    }

    @GetMapping("/random")
    public Result<Food> randomSelect() {
        return foodService.randomSelect();
    }

    @GetMapping("/random/{category}")
    public Result<Food> randomSelectByCategory(@PathVariable String category) {
        return foodService.randomSelectByCategory(category);
    }

    @PostMapping("/select")
    public Result<History> selectFood(@RequestParam Long userId, @RequestBody Food food) {
        if (userId == null || food == null || food.getId() == null) {
            return Result.error("参数错误");
        }
        return historyService.saveHistory(userId, food);
    }
}
