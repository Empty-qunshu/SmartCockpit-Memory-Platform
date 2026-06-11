package com.example.service;

import com.example.enums.MemoryStatusEnum;
import com.example.enums.MemoryTypeEnum;
import com.example.model.UserMemoryDO;
import com.example.repository.UserMemoryRepository;
import com.example.util.JsonUtils;
import com.example.util.RedisKeyBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Comparator;

@Service
@RequiredArgsConstructor
public class MemoryCacheService {

    private final StringRedisTemplate stringRedisTemplate;

    private final UserMemoryRepository userMemoryRepository;

    public void refresh(UserMemoryDO memory) {
        if (memory == null) {
            return;
        }

        if (!MemoryStatusEnum.ACTIVE.name().equals(memory.getStatus())) {
            evict(memory);
            return;
        }

        String payload = JsonUtils.toJson(memory);
        String typedKey = RedisKeyBuilder.typedMemoryKey(memory.getDeviceId(), memory.getTopic(), memory.getMemoryType());
        String latestKey = RedisKeyBuilder.latestMemoryKey(memory.getDeviceId(), memory.getTopic());

        if (MemoryTypeEnum.SHORT_TERM.name().equals(memory.getMemoryType())
                && memory.getTtlSeconds() != null
                && memory.getTtlSeconds() > 0) {
            Duration ttl = Duration.ofSeconds(memory.getTtlSeconds());
            stringRedisTemplate.opsForValue().set(typedKey, payload, ttl);
            refreshLatestKey(memory, payload, ttl);
            return;
        }

        stringRedisTemplate.opsForValue().set(typedKey, payload);
        refreshLatestKey(memory, payload, null);
    }

    public void evict(UserMemoryDO memory) {
        if (memory == null) {
            return;
        }
        stringRedisTemplate.delete(RedisKeyBuilder.typedMemoryKey(
                memory.getDeviceId(),
                memory.getTopic(),
                memory.getMemoryType()
        ));
        refreshLatestFromRepository(memory.getDeviceId(), memory.getTopic());
    }

    public UserMemoryDO get(String deviceId, String topic, String memoryType) {
        String json = stringRedisTemplate.opsForValue().get(RedisKeyBuilder.typedMemoryKey(deviceId, topic, memoryType));
        if (json == null || json.isBlank()) {
            return null;
        }
        return JsonUtils.fromJson(json, UserMemoryDO.class);
    }

    public UserMemoryDO getLatest(String deviceId, String topic) {
        String json = stringRedisTemplate.opsForValue().get(RedisKeyBuilder.latestMemoryKey(deviceId, topic));
        if (json == null || json.isBlank()) {
            return null;
        }
        return JsonUtils.fromJson(json, UserMemoryDO.class);
    }

    private void refreshLatestKey(UserMemoryDO memory, String payload, Duration ttl) {
        String latestKey = RedisKeyBuilder.latestMemoryKey(memory.getDeviceId(), memory.getTopic());
        UserMemoryDO cachedLatest = getLatest(memory.getDeviceId(), memory.getTopic());
        if (cachedLatest != null
                && cachedLatest.getVersion() != null
                && memory.getVersion() != null
                && cachedLatest.getVersion() > memory.getVersion()) {
            return;
        }

        if (ttl == null) {
            stringRedisTemplate.opsForValue().set(latestKey, payload);
        } else {
            stringRedisTemplate.opsForValue().set(latestKey, payload, ttl);
        }
    }

    private void refreshLatestFromRepository(String deviceId, String topic) {
        String latestKey = RedisKeyBuilder.latestMemoryKey(deviceId, topic);
        UserMemoryDO fallback = userMemoryRepository.findActiveByDeviceId(deviceId)
                .stream()
                .filter(memory -> topic.equals(memory.getTopic()))
                .max(Comparator.comparing(UserMemoryDO::getVersion, Comparator.nullsLast(Long::compareTo)))
                .orElse(null);
        if (fallback == null) {
            stringRedisTemplate.delete(latestKey);
            return;
        }
        refresh(fallback);
    }
}
