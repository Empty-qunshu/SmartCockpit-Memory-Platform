package com.example.job;

import com.example.enums.MemoryEventTypeEnum;
import com.example.model.UserMemoryDO;
import com.example.publisher.MemoryUpdatePublisher;
import com.example.repository.UserMemoryRepository;
import com.example.service.MemoryCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class MemoryLifecycleJob {

    private final UserMemoryRepository userMemoryRepository;

    private final MemoryCacheService memoryCacheService;

    private final MemoryUpdatePublisher memoryUpdatePublisher;

    @Scheduled(fixedDelayString = "${memory.lifecycle.expire-scan-delay-ms:60000}")
    public void expireShortTermMemories() {
        try {
            List<UserMemoryDO> expiredMemories = userMemoryRepository.findExpiredShortTermMemories(LocalDateTime.now());
            if (expiredMemories.isEmpty()) {
                return;
            }

            for (UserMemoryDO memory : expiredMemories) {
                if (!userMemoryRepository.markExpired(memory.getId())) {
                    continue;
                }
                memoryCacheService.evict(memory);
                memoryUpdatePublisher.publish(memory, MemoryEventTypeEnum.INVALIDATE);
            }

            log.info("Expired short-term memory count: {}", expiredMemories.size());
        } catch (Exception e) {
            log.warn("Skip short-term memory expiration scan because storage is not ready: {}", rootMessage(e));
        }
    }

    private String rootMessage(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null) {
            current = current.getCause();
        }
        return current.getMessage();
    }
}
