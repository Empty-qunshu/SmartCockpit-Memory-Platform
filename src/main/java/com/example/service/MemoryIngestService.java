package com.example.service;

import com.example.dto.MemoryEventDTO;
import com.example.enums.MemoryEventTypeEnum;
import com.example.model.UserMemoryDO;
import com.example.publisher.MemoryUpdatePublisher;
import com.example.repository.UserMemoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemoryIngestService {

    private final MemoryValidateService memoryValidateService;

    private final MemoryLifecycleService memoryLifecycleService;

    private final MemoryVersionService memoryVersionService;

    private final UserMemoryRepository userMemoryRepository;

    private final MemoryCacheService memoryCacheService;

    private final MemoryUpdatePublisher memoryUpdatePublisher;

    public void ingest(MemoryEventDTO event) {
        memoryValidateService.validate(event);

        if (memoryLifecycleService.isExpired(event)) {
            log.info("Ignore expired short-term memory, deviceId={}, topic={}, version={}",
                    event.getDeviceId(), event.getTopic(), event.getVersion());
            return;
        }

        UserMemoryDO current = userMemoryRepository.findCurrentMemory(
                event.getDeviceId(),
                event.getTopic(),
                event.getMemoryType().name()
        );
        if (!memoryVersionService.isNewer(event, current)) {
            log.info("Ignore stale memory event, deviceId={}, topic={}, incomingVersion={}, currentVersion={}",
                    event.getDeviceId(), event.getTopic(), event.getVersion(), current.getVersion());
            return;
        }

        UserMemoryDO memory = memoryLifecycleService.toUserMemoryDO(event);
        UserMemoryDO saved = userMemoryRepository.saveOrUpdateByBusinessKey(memory);
        if (saved == null || saved.getVersion() == null || !saved.getVersion().equals(event.getVersion())) {
            log.info("Ignore memory event because a newer version already exists, deviceId={}, topic={}, incomingVersion={}, savedVersion={}",
                    event.getDeviceId(), event.getTopic(), event.getVersion(), saved == null ? null : saved.getVersion());
            return;
        }

        memoryCacheService.refresh(saved);

        MemoryEventTypeEnum eventType = MemoryEventTypeEnum.INVALIDATE.name().equalsIgnoreCase(event.getEventType())
                ? MemoryEventTypeEnum.INVALIDATE
                : MemoryEventTypeEnum.UPSERT;
        memoryUpdatePublisher.publish(saved, eventType);
    }
}
