package com.example.controller;

import com.example.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/health")
@RequiredArgsConstructor
public class HealthController {

    private final DataSource dataSource;

    private final StringRedisTemplate stringRedisTemplate;

    @Value("${spring.kafka.bootstrap-servers}")
    private String kafkaBootstrapServers;

    @GetMapping
    public ApiResponse<Map<String, Object>> health() throws Exception {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("application", "UP");
        data.put("kafkaBootstrapServers", kafkaBootstrapServers);
        data.put("redis", pingRedis());
        data.put("mysql", pingMysql());
        return ApiResponse.ok(data);
    }

    private String pingRedis() {
        try (RedisConnection connection = stringRedisTemplate.getConnectionFactory().getConnection()) {
            String pong = connection.ping();
            return pong == null ? "UNKNOWN" : pong;
        } catch (Exception e) {
            return "DOWN";
        }
    }

    private String pingMysql() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.isValid(2) ? "UP" : "DOWN";
        } catch (Exception e) {
            return "DOWN";
        }
    }
}
