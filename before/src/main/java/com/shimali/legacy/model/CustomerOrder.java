package com.shimali.legacy.model;

import java.math.BigDecimal;
import java.util.Objects;

// Java 8 style: verbose POJO with getters/setters/equals/hashCode
public class CustomerOrder {

    private String orderId;
    private String customerId;
    private String productId;
    private BigDecimal amount;
    private String status;

    public CustomerOrder() {}

    public CustomerOrder(String orderId, String customerId,
                         String productId, BigDecimal amount, String status) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.productId = productId;
        this.amount = amount;
        this.status = status;
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CustomerOrder)) return false;
        CustomerOrder that = (CustomerOrder) o;
        return Objects.equals(orderId, that.orderId);
    }

    @Override
    public int hashCode() { return Objects.hash(orderId); }

    @Override
    public String toString() {
        return "CustomerOrder{orderId='" + orderId + "', customerId='" + customerId +
               "', productId='" + productId + "', amount=" + amount +
               ", status='" + status + "'}";
    }
}
