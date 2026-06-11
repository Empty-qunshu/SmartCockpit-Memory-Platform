package com.example.service;

import com.example.dto.MemoryEventDTO;
import com.example.enums.MemoryEventTypeEnum;
import com.example.enums.MemoryTopicEnum;
import com.example.enums.MemoryTypeEnum;
import com.example.exception.ErrorCode;
import com.example.exception.MemoryBizException;
import org.springframework.stereotype.Service;

@Service
public class MemoryValidateService {

    public void validate(MemoryEventDTO event) {
        if (event == null
                || isBlank(event.getMemoryId())
                || isBlank(event.getDeviceId())
                || isBlank(event.getTopic())
                || event.getMemoryType() == null
                || event.getVersion() == null
                || event.getVersion() < 0) {
            throw new MemoryBizException(ErrorCode.INVALID_MEMORY_EVENT);
        }

        if (!MemoryTopicEnum.contains(event.getTopic())) {
            throw new MemoryBizException(ErrorCode.INVALID_MEMORY_EVENT, "Unsupported memory topic: " + event.getTopic());
        }

        MemoryEventTypeEnum eventType = parseEventType(event.getEventType());
        if (MemoryEventTypeEnum.UPSERT == eventType && (event.getContent() == null || event.getContent().isEmpty())) {
            throw new MemoryBizException(ErrorCode.INVALID_MEMORY_EVENT, "Memory content is required for UPSERT");
        }

        if (MemoryTypeEnum.SHORT_TERM == event.getMemoryType()
                && event.getTtlSeconds() != null
                && event.getTtlSeconds() <= 0) {
            throw new MemoryBizException(ErrorCode.INVALID_MEMORY_EVENT, "ttlSeconds must be positive");
        }
    }

    private MemoryEventTypeEnum parseEventType(String eventType) {
        if (isBlank(eventType)) {
            return MemoryEventTypeEnum.UPSERT;
        }
        try {
            return MemoryEventTypeEnum.valueOf(eventType.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new MemoryBizException(ErrorCode.INVALID_EVENT_TYPE, e);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
