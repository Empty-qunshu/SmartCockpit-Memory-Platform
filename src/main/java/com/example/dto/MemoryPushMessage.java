package com.example.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MemoryPushMessage {

    private String deviceId;

    private String topic;

    private String memoryType;

    private String eventType;

    private Long version;

    private MemoryVO memory;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime pushTime;
}
