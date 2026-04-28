package com.eatwhat.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eatwhat.common.Result;
import com.eatwhat.dto.HistoryDTO;
import com.eatwhat.entity.Food;
import com.eatwhat.entity.History;
import com.eatwhat.entity.User;
import com.eatwhat.mapper.HistoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class HistoryService extends ServiceImpl<HistoryMapper, History> {

    @Autowired
    private UserService userService;

    public Result<History> saveHistory(Long userId, Food food) {
        History history = new History();
        history.setUserId(userId);
        history.setFoodId(food.getId());
        history.setFoodName(food.getName());
        history.setCreateTime(LocalDateTime.now());

        this.save(history);
        return Result.success(history);
    }

    public Result<List<History>> getUserHistory(Long userId) {
        LambdaQueryWrapper<History> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(History::getUserId, userId);
        queryWrapper.orderByDesc(History::getCreateTime);
        List<History> histories = this.list(queryWrapper);
        return Result.success(histories);
    }

    public Result<List<HistoryDTO>> getAllHistory() {
        LambdaQueryWrapper<History> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(History::getCreateTime);
        List<History> histories = this.list(queryWrapper);

        if (histories == null || histories.isEmpty()) {
            return Result.success(new ArrayList<>());
        }

        Set<Long> userIds = histories.stream()
                .map(History::getUserId)
                .collect(Collectors.toSet());

        LambdaQueryWrapper<User> userQueryWrapper = new LambdaQueryWrapper<>();
        userQueryWrapper.in(User::getId, userIds);
        List<User> users = userService.list(userQueryWrapper);

        Map<Long, String> userMap = users.stream()
                .collect(Collectors.toMap(User::getId, User::getUsername));

        List<HistoryDTO> historyDTOList = histories.stream().map(h -> {
            HistoryDTO dto = new HistoryDTO();
            dto.setId(h.getId());
            dto.setUserId(h.getUserId());
            dto.setUsername(userMap.get(h.getUserId()));
            dto.setFoodId(h.getFoodId());
            dto.setFoodName(h.getFoodName());
            dto.setCreateTime(h.getCreateTime());
            return dto;
        }).collect(Collectors.toList());

        return Result.success(historyDTOList);
    }
}
