package com.advisor.order;

import jakarta.persistence.*;

@Entity
@Table(name = "orders")
public class CustomerOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long productId;
    private int quantity;
    private String status;

    protected CustomerOrder() {}

    public CustomerOrder(Long productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
        this.status = "PENDING";
    }

    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
