package com.example.exception;

public enum ErrorCode {
    INVALID_MEMORY_EVENT("MEMORY_001", "Invalid memory event"),
    INVALID_MEMORY_TYPE("MEMORY_002", "Invalid memory type"),
    INVALID_EVENT_TYPE("MEMORY_003", "Invalid event type"),
    MEMORY_NOT_FOUND("MEMORY_004", "Memory not found"),
    CACHE_SERIALIZE_FAILED("MEMORY_005", "Failed to serialize memory cache"),
    CACHE_DESERIALIZE_FAILED("MEMORY_006", "Failed to deserialize memory cache");

    private final String code;

    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
