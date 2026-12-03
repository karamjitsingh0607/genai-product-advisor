package com.advisor.order;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class InventoryResultListener {

    private final OrderRepository orders;
    private final ObjectMapper mapper;

    public InventoryResultListener(OrderRepository orders, ObjectMapper mapper) {
        this.orders = orders;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "inventory.reserved")
    public void onReserved(String message) throws JsonProcessingException {
        updateStatus(message, "CONFIRMED");
    }

    @KafkaListener(topics = "inventory.rejected")
    public void onRejected(String message) throws JsonProcessingException {
        updateStatus(message, "REJECTED");
    }

    private void updateStatus(String message, String status) throws JsonProcessingException {
        long orderId = mapper.readTree(message).get("orderId").asLong();
        orders.findById(orderId).ifPresent(order -> {
            order.setStatus(status);
            orders.save(order);
        });
    }
}
