package com.advisor.inventory;

import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    private final ProductRepository products;
    private final ReservationRepository reservations;

    public InventoryService(ProductRepository products, ReservationRepository reservations) {
        this.products = products;
        this.reservations = reservations;
    }

    @Transactional
    public Reservation reserve(Long orderId, Long productId, int quantity) {
        return reservations.findById(orderId).orElseGet(() -> {
            Product product = products.findById(productId).orElse(null);
            boolean ok = product != null && product.reserve(quantity);
            BigDecimal amount = ok
                    ? product.getPrice().multiply(BigDecimal.valueOf(quantity))
                    : BigDecimal.ZERO;
            return reservations.save(new Reservation(orderId, ok, amount));
        });
    }
}
