package com.eatwhat.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eatwhat.common.Result;
import com.eatwhat.entity.Food;
import com.eatwhat.mapper.FoodMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
public class FoodService extends ServiceImpl<FoodMapper, Food> {

    public Result<List<Food>> getAllFoods() {
        LambdaQueryWrapper<Food> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Food::getCreateTime);
        List<Food> foods = this.list(queryWrapper);
        return Result.success(foods);
    }

    public Result<Food> randomSelect() {
        LambdaQueryWrapper<Food> queryWrapper = new LambdaQueryWrapper<>();
        List<Food> foods = this.list(queryWrapper);

        if (foods == null || foods.isEmpty()) {
            return Result.error("暂无菜品数据");
        }

        Random random = new Random();
        int index = random.nextInt(foods.size());
        return Result.success(foods.get(index));
    }

    public Result<Food> randomSelectByCategory(String category) {
        LambdaQueryWrapper<Food> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Food::getCategory, category);
        List<Food> foods = this.list(queryWrapper);

        if (foods == null || foods.isEmpty()) {
            return Result.error("该分类暂无菜品数据");
        }

        Random random = new Random();
        int index = random.nextInt(foods.size());
        return Result.success(foods.get(index));
    }
}
