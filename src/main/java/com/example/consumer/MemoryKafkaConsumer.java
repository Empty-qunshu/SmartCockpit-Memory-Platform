package com.example.consumer;

import com.example.dto.MemoryEventDTO;
import com.example.service.MemoryIngestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MemoryKafkaConsumer {

    private final ObjectMapper objectMapper;

    private final MemoryIngestService memoryIngestService;

    @KafkaListener(
            topics = "${memory.kafka.raw-topic:memory-raw-event}",
            groupId = "${spring.kafka.consumer.group-id:memory-consumer}"
    )
    public void onMessage(String message) {
        log.info("Received raw memory message: {}", message);

        try {
            MemoryEventDTO event = objectMapper.readValue(message, MemoryEventDTO.class);
            memoryIngestService.ingest(event);
        } catch (Exception e) {
            log.error("Failed to handle raw memory message: {}", message, e);
        }
    }
}
