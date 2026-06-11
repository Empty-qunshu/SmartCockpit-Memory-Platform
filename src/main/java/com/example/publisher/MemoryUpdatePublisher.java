package com.example.publisher;

import com.example.dto.MemoryUpdateEvent;
import com.example.enums.MemoryEventTypeEnum;
import com.example.model.UserMemoryDO;
import com.example.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MemoryUpdatePublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${memory.kafka.update-topic:memory-update-event}")
    private String updateTopic;

    public void publish(UserMemoryDO memory) {
        publish(memory, MemoryEventTypeEnum.UPSERT);
    }

    public void publish(UserMemoryDO memory, MemoryEventTypeEnum eventType) {
        if (memory == null) {
            return;
        }

        MemoryUpdateEvent event = new MemoryUpdateEvent();
        event.setDeviceId(memory.getDeviceId());
        event.setTopic(memory.getTopic());
        event.setMemoryType(memory.getMemoryType());
        event.setVersion(memory.getVersion());
        event.setEventType(eventType.name());

        String payload = JsonUtils.toJson(event);
        kafkaTemplate.send(updateTopic, memory.getDeviceId(), payload);
        log.info("Published memory update event: {}", payload);
    }
}
