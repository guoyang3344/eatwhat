package com.eatwhat.controller;

import com.eatwhat.common.Result;
import com.eatwhat.dto.HistoryDTO;
import com.eatwhat.entity.History;
import com.eatwhat.service.HistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/history")
public class HistoryController {

    @Autowired
    private HistoryService historyService;

    @GetMapping("/user/{userId}")
    public Result<List<History>> getUserHistory(@PathVariable Long userId) {
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }
        return historyService.getUserHistory(userId);
    }

    @GetMapping("/all")
    public Result<List<HistoryDTO>> getAllHistory() {
        return historyService.getAllHistory();
    }
}
