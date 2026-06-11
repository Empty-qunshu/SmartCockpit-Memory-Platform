package com.example.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class MemoryVO {

    private String deviceId;

    private String topic;

    private String memoryType;

    private Map<String, Object> content;

    private BigDecimal score;

    private Long version;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireAt;

    private String status;
}
