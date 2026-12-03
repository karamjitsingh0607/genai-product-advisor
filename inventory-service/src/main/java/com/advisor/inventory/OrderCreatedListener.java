package com.advisor.inventory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderCreatedListener {

    record OrderCreated(Long orderId, Long productId, int quantity) {}

    private final InventoryService inventory;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public OrderCreatedListener(InventoryService inventory, KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.inventory = inventory;
        this.kafka = kafka;
        this.mapper = mapper;
    }

    // On a version conflict the transaction rolls back and Spring Kafka redelivers the message.
    @KafkaListener(topics = "order.created")
    public void onOrderCreated(String message) throws JsonProcessingException {
        OrderCreated event = mapper.readValue(message, OrderCreated.class);
        Reservation result = inventory.reserve(event.orderId(), event.productId(), event.quantity());
        String topic = result.isReserved() ? "inventory.reserved" : "inventory.rejected";
        kafka.send(topic, event.orderId().toString(), mapper.writeValueAsString(result));
    }
}
