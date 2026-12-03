package com.advisor.inventory;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class TopicConfig {
    @Bean
    NewTopic orderCreatedTopic() {
        return TopicBuilder.name("order.created").partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic inventoryReservedTopic() {
        return TopicBuilder.name("inventory.reserved").partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic inventoryRejectedTopic() {
        return TopicBuilder.name("inventory.rejected").partitions(1).replicas(1).build();
    }
}
