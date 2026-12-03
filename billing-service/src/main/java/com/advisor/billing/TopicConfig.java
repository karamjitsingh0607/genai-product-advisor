package com.advisor.billing;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class TopicConfig {
    @Bean
    NewTopic inventoryReservedTopic() {
        return TopicBuilder.name("inventory.reserved").partitions(1).replicas(1).build();
    }
}
