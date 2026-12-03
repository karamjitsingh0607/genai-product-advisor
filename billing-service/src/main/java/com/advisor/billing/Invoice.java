package com.advisor.billing;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class Invoice {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private Long orderId;
    private BigDecimal amount;

    protected Invoice() {}

    public Invoice(Long orderId, BigDecimal amount) {
        this.orderId = orderId;
        this.amount = amount;
    }

    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public BigDecimal getAmount() { return amount; }
}
