package com.example.repository;

import com.example.mapper.UserMemoryMapper;
import com.example.model.UserMemoryDO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class UserMemoryRepository {

    private static final int EXPIRE_BATCH_SIZE = 200;

    private final UserMemoryMapper userMemoryMapper;

    public UserMemoryDO findCurrentMemory(String deviceId, String topic, String memoryType) {
        return userMemoryMapper.findCurrentMemory(deviceId, topic, memoryType);
    }

    public UserMemoryDO findActiveMemory(String deviceId, String topic, String memoryType) {
        return userMemoryMapper.findActiveMemory(deviceId, topic, memoryType, LocalDateTime.now());
    }

    public List<UserMemoryDO> findActiveByDeviceId(String deviceId) {
        return userMemoryMapper.findActiveByDeviceId(deviceId, LocalDateTime.now());
    }

    public List<UserMemoryDO> findExpiredShortTermMemories(LocalDateTime now) {
        return userMemoryMapper.findExpiredShortTermMemories(now, EXPIRE_BATCH_SIZE);
    }

    public UserMemoryDO saveOrUpdateByBusinessKey(UserMemoryDO memory) {
        userMemoryMapper.upsertIfNewer(memory);
        return findCurrentMemory(memory.getDeviceId(), memory.getTopic(), memory.getMemoryType());
    }

    public boolean markExpired(Long id) {
        return userMemoryMapper.markExpired(id) > 0;
    }
}
