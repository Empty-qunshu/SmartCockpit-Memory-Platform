package com.example.controller;

import com.example.dto.ApiResponse;
import com.example.dto.DeviceSessionVO;
import com.example.dto.MemoryVO;
import com.example.service.MemoryQueryService;
import com.example.session.DeviceSessionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/memory")
@RequiredArgsConstructor
public class MemoryQueryController {

    private final MemoryQueryService memoryQueryService;

    private final DeviceSessionManager deviceSessionManager;

    @GetMapping("/latest")
    public ApiResponse<?> latest(@RequestParam String deviceId,
                                 @RequestParam(required = false) String topic,
                                 @RequestParam(required = false) String memoryType) {
        if (topic == null || topic.isBlank()) {
            List<MemoryVO> memories = memoryQueryService.queryLatest(deviceId);
            return ApiResponse.ok(memories);
        }
        return ApiResponse.ok(memoryQueryService.queryLatest(deviceId, topic, memoryType));
    }

    @GetMapping("/sessions")
    public ApiResponse<List<DeviceSessionVO>> sessions() {
        return ApiResponse.ok(deviceSessionManager.onlineSessions());
    }
}
