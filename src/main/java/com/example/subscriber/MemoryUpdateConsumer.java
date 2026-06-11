package com.example.subscriber;

import com.example.dto.MemoryUpdateEvent;
import com.example.dto.MemoryVO;
import com.example.enums.MemoryEventTypeEnum;
import com.example.service.MemoryPushService;
import com.example.service.MemoryQueryService;
import com.example.session.DeviceSessionManager;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MemoryUpdateConsumer {

    private final ObjectMapper objectMapper;

    private final DeviceSessionManager deviceSessionManager;

    private final MemoryQueryService memoryQueryService;

    private final MemoryPushService memoryPushService;

    @KafkaListener(
            topics = "${memory.kafka.update-topic:memory-update-event}",
            groupId = "${memory.gateway.group-id:memory-gateway}"
    )
    public void onMemoryUpdate(String message) {
        try {
            MemoryUpdateEvent event = objectMapper.readValue(message, MemoryUpdateEvent.class);
            if (!deviceSessionManager.isOnline(event.getDeviceId())) {
                log.info("Skip update event because target device is offline, deviceId={}", event.getDeviceId());
                return;
            }

            if (MemoryEventTypeEnum.INVALIDATE.name().equals(event.getEventType())) {
                memoryPushService.pushInvalidate(event);
                return;
            }

            MemoryVO memory = memoryQueryService.queryLatest(event);
            if (memory == null) {
                memoryPushService.pushInvalidate(event);
                return;
            }
            memoryPushService.push(event.getDeviceId(), memory);
        } catch (Exception e) {
            log.error("Failed to handle memory update event: {}", message, e);
        }
    }
}
