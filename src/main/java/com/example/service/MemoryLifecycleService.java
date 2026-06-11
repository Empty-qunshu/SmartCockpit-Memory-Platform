package com.example.service;

import com.example.dto.MemoryEventDTO;
import com.example.enums.MemoryEventTypeEnum;
import com.example.enums.MemoryStatusEnum;
import com.example.enums.MemoryTypeEnum;
import com.example.model.UserMemoryDO;
import com.example.util.JsonUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class MemoryLifecycleService {

    public boolean isExpired(MemoryEventDTO event) {
        if (MemoryEventTypeEnum.INVALIDATE.name().equalsIgnoreCase(event.getEventType())) {
            return false;
        }
        return MemoryTypeEnum.SHORT_TERM == event.getMemoryType()
                && event.getExpireAt() != null
                && !event.getExpireAt().isAfter(LocalDateTime.now());
    }

    public UserMemoryDO toUserMemoryDO(MemoryEventDTO event) {
        UserMemoryDO memory = new UserMemoryDO();
        memory.setMemoryId(event.getMemoryId());
        memory.setDeviceId(event.getDeviceId());
        memory.setTopic(event.getTopic());
        memory.setMemoryType(event.getMemoryType().name());
        memory.setContent(JsonUtils.toJson(event.getContent()));
        memory.setScore(event.getScore());
        memory.setVersion(event.getVersion());
        memory.setTtlSeconds(event.getTtlSeconds());
        memory.setExpireAt(resolveExpireAt(event));

        if (MemoryEventTypeEnum.INVALIDATE.name().equalsIgnoreCase(event.getEventType())) {
            memory.setStatus(MemoryStatusEnum.DELETED.name());
        } else {
            memory.setStatus(MemoryStatusEnum.ACTIVE.name());
        }
        return memory;
    }

    private LocalDateTime resolveExpireAt(MemoryEventDTO event) {
        if (MemoryTypeEnum.LONG_TERM == event.getMemoryType()) {
            return null;
        }
        if (event.getExpireAt() != null) {
            return event.getExpireAt();
        }
        if (event.getTtlSeconds() != null && event.getTtlSeconds() > 0) {
            return LocalDateTime.now().plusSeconds(event.getTtlSeconds());
        }
        return null;
    }
}
