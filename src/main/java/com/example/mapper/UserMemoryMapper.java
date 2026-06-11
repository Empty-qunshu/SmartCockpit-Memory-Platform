package com.example.mapper;

import com.example.model.UserMemoryDO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface UserMemoryMapper {

    @Select("""
            SELECT id, memory_id AS memoryId, device_id AS deviceId, topic, memory_type AS memoryType,
                   content, score, version, status, ttl_seconds AS ttlSeconds,
                   expire_at AS expireAt, created_at AS createdAt, updated_at AS updatedAt
            FROM user_memory
            WHERE device_id = #{deviceId}
              AND topic = #{topic}
              AND memory_type = #{memoryType}
            LIMIT 1
            """)
    UserMemoryDO findCurrentMemory(@Param("deviceId") String deviceId,
                                   @Param("topic") String topic,
                                   @Param("memoryType") String memoryType);

    @Select("""
            SELECT id, memory_id AS memoryId, device_id AS deviceId, topic, memory_type AS memoryType,
                   content, score, version, status, ttl_seconds AS ttlSeconds,
                   expire_at AS expireAt, created_at AS createdAt, updated_at AS updatedAt
            FROM user_memory
            WHERE device_id = #{deviceId}
              AND status = 'ACTIVE'
              AND (expire_at IS NULL OR expire_at > #{now})
            ORDER BY topic, memory_type
            """)
    List<UserMemoryDO> findActiveByDeviceId(@Param("deviceId") String deviceId,
                                            @Param("now") LocalDateTime now);

    @Select("""
            SELECT id, memory_id AS memoryId, device_id AS deviceId, topic, memory_type AS memoryType,
                   content, score, version, status, ttl_seconds AS ttlSeconds,
                   expire_at AS expireAt, created_at AS createdAt, updated_at AS updatedAt
            FROM user_memory
            WHERE device_id = #{deviceId}
              AND topic = #{topic}
              AND memory_type = #{memoryType}
              AND status = 'ACTIVE'
              AND (expire_at IS NULL OR expire_at > #{now})
            LIMIT 1
            """)
    UserMemoryDO findActiveMemory(@Param("deviceId") String deviceId,
                                  @Param("topic") String topic,
                                  @Param("memoryType") String memoryType,
                                  @Param("now") LocalDateTime now);

    @Select("""
            SELECT id, memory_id AS memoryId, device_id AS deviceId, topic, memory_type AS memoryType,
                   content, score, version, status, ttl_seconds AS ttlSeconds,
                   expire_at AS expireAt, created_at AS createdAt, updated_at AS updatedAt
            FROM user_memory
            WHERE memory_type = 'SHORT_TERM'
              AND status = 'ACTIVE'
              AND expire_at IS NOT NULL
              AND expire_at <= #{now}
            LIMIT #{limit}
            """)
    List<UserMemoryDO> findExpiredShortTermMemories(@Param("now") LocalDateTime now,
                                                    @Param("limit") int limit);

    @Insert("""
            INSERT INTO user_memory(memory_id, device_id, topic, memory_type, content, score, version,
                                    status, ttl_seconds, expire_at, created_at, updated_at)
            VALUES(#{memoryId}, #{deviceId}, #{topic}, #{memoryType}, #{content}, #{score}, #{version},
                   #{status}, #{ttlSeconds}, #{expireAt}, NOW(), NOW())
            """)
    int insert(UserMemoryDO memory);

    @Insert("""
            INSERT INTO user_memory(memory_id, device_id, topic, memory_type, content, score, version,
                                    status, ttl_seconds, expire_at, created_at, updated_at)
            VALUES(#{memoryId}, #{deviceId}, #{topic}, #{memoryType}, #{content}, #{score}, #{version},
                   #{status}, #{ttlSeconds}, #{expireAt}, NOW(), NOW())
            ON DUPLICATE KEY UPDATE
                memory_id = IF(VALUES(version) > version, VALUES(memory_id), memory_id),
                content = IF(VALUES(version) > version, VALUES(content), content),
                score = IF(VALUES(version) > version, VALUES(score), score),
                status = IF(VALUES(version) > version, VALUES(status), status),
                ttl_seconds = IF(VALUES(version) > version, VALUES(ttl_seconds), ttl_seconds),
                expire_at = IF(VALUES(version) > version, VALUES(expire_at), expire_at),
                version = IF(VALUES(version) > version, VALUES(version), version),
                updated_at = IF(VALUES(version) > version, NOW(), updated_at)
            """)
    int upsertIfNewer(UserMemoryDO memory);

    @Update("""
            UPDATE user_memory
            SET memory_id = #{memoryId},
                content = #{content},
                score = #{score},
                version = #{version},
                status = #{status},
                ttl_seconds = #{ttlSeconds},
                expire_at = #{expireAt},
                updated_at = NOW()
            WHERE id = #{id}
            """)
    int updateById(UserMemoryDO memory);

    @Update("""
            UPDATE user_memory
            SET status = 'EXPIRED',
                updated_at = NOW()
            WHERE id = #{id}
              AND status = 'ACTIVE'
            """)
    int markExpired(@Param("id") Long id);
}
