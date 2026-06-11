package com.example.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DeviceSessionVO {

    private String deviceId;

    private LocalDateTime connectedAt;
}
