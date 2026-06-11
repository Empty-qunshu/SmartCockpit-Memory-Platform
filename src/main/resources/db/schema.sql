CREATE DATABASE IF NOT EXISTS smartcockpit_memory
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE smartcockpit_memory;

CREATE TABLE IF NOT EXISTS user_memory (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Primary key',
    memory_id VARCHAR(64) NOT NULL COMMENT 'Business memory id',
    device_id VARCHAR(64) NOT NULL COMMENT 'Device or vehicle id',
    topic VARCHAR(32) NOT NULL COMMENT 'Memory topic',
    memory_type VARCHAR(16) NOT NULL COMMENT 'SHORT_TERM or LONG_TERM',
    content JSON NOT NULL COMMENT 'Memory payload',
    score DECIMAL(5, 4) NOT NULL DEFAULT 0 COMMENT 'Confidence score',
    version BIGINT NOT NULL COMMENT 'Version for idempotency',
    status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE / EXPIRED / DELETED',
    ttl_seconds INT DEFAULT NULL COMMENT 'TTL for short-term memory',
    expire_at DATETIME DEFAULT NULL COMMENT 'Expiration time',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',

    UNIQUE KEY uk_device_topic_type (device_id, topic, memory_type),
    KEY idx_memory_id (memory_id),
    KEY idx_expire_status (memory_type, status, expire_at),
    KEY idx_device_status (device_id, status)
) COMMENT='User memory table';
