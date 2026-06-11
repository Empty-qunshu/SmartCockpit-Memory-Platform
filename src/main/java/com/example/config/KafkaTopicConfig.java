package com.example.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Value("${memory.kafka.raw-topic:memory-raw-event}")
    private String rawTopic;

    @Value("${memory.kafka.update-topic:memory-update-event}")
    private String updateTopic;

    @Bean
    public NewTopic memoryRawTopic() {
        return TopicBuilder.name(rawTopic)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic memoryUpdateTopic() {
        return TopicBuilder.name(updateTopic)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
