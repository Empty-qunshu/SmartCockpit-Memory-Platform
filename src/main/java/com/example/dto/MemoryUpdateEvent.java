package com.example.dto;

import lombok.Data;

@Data
public class MemoryUpdateEvent {

    private String deviceId;

    private String topic;

    private String memoryType;

    private Long version;

    private String eventType = "UPSERT";
}
