package com.example.model;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class UserMemoryDO {

    private Long id;

    private String memoryId;

    private String deviceId;

    private String topic;

    private String memoryType;

    private String content;

    private BigDecimal score;

    private Long version;

    private String status;

    private Integer ttlSeconds;

    private LocalDateTime expireAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
