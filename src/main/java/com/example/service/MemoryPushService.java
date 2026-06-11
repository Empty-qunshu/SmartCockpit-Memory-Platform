package com.example.service;

import com.example.dto.MemoryPushMessage;
import com.example.dto.MemoryUpdateEvent;
import com.example.dto.MemoryVO;
import com.example.enums.MemoryEventTypeEnum;
import com.example.session.DeviceSessionManager;
import com.example.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemoryPushService {

    private final DeviceSessionManager deviceSessionManager;

    public boolean push(String deviceId, MemoryVO memory) {
        MemoryPushMessage message = new MemoryPushMessage();
        message.setDeviceId(deviceId);
        message.setTopic(memory.getTopic());
        message.setMemoryType(memory.getMemoryType());
        message.setVersion(memory.getVersion());
        message.setEventType(MemoryEventTypeEnum.UPSERT.name());
        message.setMemory(memory);
        message.setPushTime(LocalDateTime.now());
        return send(deviceId, message);
    }

    public boolean pushInvalidate(MemoryUpdateEvent event) {
        MemoryPushMessage message = new MemoryPushMessage();
        message.setDeviceId(event.getDeviceId());
        message.setTopic(event.getTopic());
        message.setMemoryType(event.getMemoryType());
        message.setVersion(event.getVersion());
        message.setEventType(MemoryEventTypeEnum.INVALIDATE.name());
        message.setPushTime(LocalDateTime.now());
        return send(event.getDeviceId(), message);
    }

    private boolean send(String deviceId, MemoryPushMessage message) {
        String payload = JsonUtils.toJson(message);
        boolean sent = deviceSessionManager.send(deviceId, payload);
        if (!sent) {
            log.info("Skip memory push because device is offline, deviceId={}", deviceId);
        }
        return sent;
    }
}
