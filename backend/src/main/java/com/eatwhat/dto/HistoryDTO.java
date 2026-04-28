package com.eatwhat.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class HistoryDTO {
    private Long id;
    private Long userId;
    private String username;
    private Long foodId;
    private String foodName;
    private LocalDateTime createTime;
}
