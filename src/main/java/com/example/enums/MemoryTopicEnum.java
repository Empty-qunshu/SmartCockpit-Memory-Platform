package com.example.enums;

import java.util.Arrays;

public enum MemoryTopicEnum {
    MUSIC,
    COMFORT,
    NAVIGATION,
    DRIVING,
    SCENE;

    public static boolean contains(String topic) {
        if (topic == null || topic.isBlank()) {
            return false;
        }
        return Arrays.stream(values()).anyMatch(item -> item.name().equalsIgnoreCase(topic));
    }
}
