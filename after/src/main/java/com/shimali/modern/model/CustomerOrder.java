package com.shimali.modern.model;

import java.math.BigDecimal;

/**
 * Java 21 Record — replaces 50+ lines of boilerplate POJO.
 * Records are:
 *   - Immutable by default
 *   - Auto-generate constructor, getters, equals, hashCode, toString
 *   - Perfect for DTOs and value objects
 *
 * BEFORE: 55 lines of boilerplate
 * AFTER:  8 lines — identical behaviour
 */
public record CustomerOrder(
        String orderId,
        String customerId,
        String productId,
        BigDecimal amount,
        String status
) {
    // Compact constructor for validation
    public CustomerOrder {
        if (amount != null && amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
    }

    // Custom method — records support instance methods
    public boolean isPending() {
        return "PENDING".equals(status);
    }

    public CustomerOrder withStatus(String newStatus) {
        return new CustomerOrder(orderId, customerId, productId, amount, newStatus);
    }
}
