package com.example.service;

import com.example.dto.MemoryUpdateEvent;
import com.example.dto.MemoryVO;
import com.example.enums.MemoryStatusEnum;
import com.example.model.UserMemoryDO;
import com.example.repository.UserMemoryRepository;
import com.example.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MemoryQueryService {

    private final MemoryCacheService memoryCacheService;

    private final UserMemoryRepository userMemoryRepository;

    public List<MemoryVO> queryLatest(String deviceId) {
        return userMemoryRepository.findActiveByDeviceId(deviceId)
                .stream()
                .filter(this::isActive)
                .map(this::toVO)
                .toList();
    }

    public MemoryVO queryLatest(String deviceId, String topic, String memoryType) {
        UserMemoryDO memory = memoryType == null || memoryType.isBlank()
                ? memoryCacheService.getLatest(deviceId, topic)
                : memoryCacheService.get(deviceId, topic, memoryType);

        if (!isActive(memory)) {
            memory = findFromRepository(deviceId, topic, memoryType);
        }
        return isActive(memory) ? toVO(memory) : null;
    }

    public MemoryVO queryLatest(MemoryUpdateEvent event) {
        MemoryVO memory = queryLatest(event.getDeviceId(), event.getTopic(), event.getMemoryType());
        if (memory == null || event.getVersion() == null) {
            return memory;
        }
        return memory.getVersion() != null && memory.getVersion() >= event.getVersion() ? memory : null;
    }

    private UserMemoryDO findFromRepository(String deviceId, String topic, String memoryType) {
        if (memoryType != null && !memoryType.isBlank()) {
            return userMemoryRepository.findActiveMemory(deviceId, topic, memoryType);
        }

        return userMemoryRepository.findActiveByDeviceId(deviceId)
                .stream()
                .filter(memory -> topic.equals(memory.getTopic()))
                .max(Comparator.comparing(UserMemoryDO::getVersion, Comparator.nullsLast(Long::compareTo)))
                .orElse(null);
    }

    private boolean isActive(UserMemoryDO memory) {
        return memory != null
                && MemoryStatusEnum.ACTIVE.name().equals(memory.getStatus())
                && (memory.getExpireAt() == null || memory.getExpireAt().isAfter(LocalDateTime.now()));
    }

    private MemoryVO toVO(UserMemoryDO memory) {
        MemoryVO vo = new MemoryVO();
        vo.setDeviceId(memory.getDeviceId());
        vo.setTopic(memory.getTopic());
        vo.setMemoryType(memory.getMemoryType());
        vo.setContent(JsonUtils.toMap(memory.getContent()));
        vo.setScore(memory.getScore());
        vo.setVersion(memory.getVersion());
        vo.setExpireAt(memory.getExpireAt());
        vo.setStatus(memory.getStatus());
        return vo;
    }
}
