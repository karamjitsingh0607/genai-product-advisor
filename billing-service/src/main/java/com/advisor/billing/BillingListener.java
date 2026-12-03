package com.advisor.billing;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class BillingListener {

    private final InvoiceRepository invoices;
    private final ObjectMapper mapper;

    public BillingListener(InvoiceRepository invoices, ObjectMapper mapper) {
        this.invoices = invoices;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "inventory.reserved")
    public void onReserved(String message) throws JsonProcessingException {
        JsonNode event = mapper.readTree(message);
        long orderId = event.get("orderId").asLong();
        if (!invoices.existsByOrderId(orderId)) {
            invoices.save(new Invoice(orderId, event.get("amount").decimalValue()));
        }
    }
}
