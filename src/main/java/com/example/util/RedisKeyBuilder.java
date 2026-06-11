package com.example.util;

import com.example.enums.MemoryTypeEnum;

public final class RedisKeyBuilder {

    private RedisKeyBuilder() {
    }

    public static String shortMemoryKey(String deviceId, String topic) {
        return "memory:short:" + deviceId + ":" + topic;
    }

    public static String longMemoryKey(String deviceId, String topic) {
        return "memory:long:" + deviceId + ":" + topic;
    }

    public static String latestMemoryKey(String deviceId, String topic) {
        return "memory:latest:" + deviceId + ":" + topic;
    }

    public static String typedMemoryKey(String deviceId, String topic, String memoryType) {
        if (MemoryTypeEnum.SHORT_TERM.name().equals(memoryType)) {
            return shortMemoryKey(deviceId, topic);
        }
        return longMemoryKey(deviceId, topic);
    }
}
