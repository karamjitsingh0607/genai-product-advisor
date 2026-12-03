package com.advisor.order;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/orders")
public class OrderController {

    record OrderRequest(@NotNull Long productId, @Min(1) int quantity) {}
    record OrderCreated(Long orderId, Long productId, int quantity) {}

    private final OrderRepository orders;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public OrderController(OrderRepository orders, KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.orders = orders;
        this.kafka = kafka;
        this.mapper = mapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CustomerOrder create(@Valid @RequestBody OrderRequest request) throws JsonProcessingException {
        CustomerOrder order = orders.save(new CustomerOrder(request.productId(), request.quantity()));
        // TODO: use a transactional outbox so the event is not lost if Kafka is down
        OrderCreated event = new OrderCreated(order.getId(), order.getProductId(), order.getQuantity());
        kafka.send("order.created", order.getId().toString(), mapper.writeValueAsString(event));
        return order;
    }

    @GetMapping("/{id}")
    public CustomerOrder get(@PathVariable Long id) {
        return orders.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
