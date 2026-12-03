package com.advisor.inventory;

import jakarta.persistence.*;
import java.math.BigDecimal;

/** One row per processed order, so a redelivered Kafka message does not deduct stock twice. */
@Entity
public class Reservation {
    @Id
    private Long orderId;
    private boolean reserved;
    private BigDecimal amount;

    protected Reservation() {}

    public Reservation(Long orderId, boolean reserved, BigDecimal amount) {
        this.orderId = orderId;
        this.reserved = reserved;
        this.amount = amount;
    }

    public Long getOrderId() { return orderId; }
    public boolean isReserved() { return reserved; }
    public BigDecimal getAmount() { return amount; }
}
