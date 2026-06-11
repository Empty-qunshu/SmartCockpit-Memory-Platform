package com.example.dto;

import com.example.enums.MemoryTypeEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class MemoryEventDTO {

    private String memoryId;

    private String deviceId;

    private String topic;

    private MemoryTypeEnum memoryType;

    private BigDecimal score;

    private Long version;

    private Integer ttlSeconds;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expireAt;

    private Map<String, Object> content;

    private String eventType = "UPSERT";
}
