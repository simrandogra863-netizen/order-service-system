package com.example.order_service_system.event;


import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.order_service_system.model.OrderStatus;


/**
 * This is the "envelope" of information we send over Kafka whenever an
 * order is placed. Notice it's plain data — no database annotations, no
 * business logic. It represents a FACT that happened ("this order was
 * placed"), not a live database row. Other services that consume this
 * event don't get access to our database — only this snapshot of data.
 *
 * Keeping this as its own class (separate from the Order entity) matters:
 * if we change something internal about how Order is stored in the
 * database, it doesn't automatically break every consumer listening to
 * this event, as long as this event shape stays stable.
 */
public class OrderPlacedEvent {

    private Long orderId;
    private String customerName;
    private String productName;
    private Integer quantity;
    private BigDecimal totalPrice;
    private OrderStatus status;
    private LocalDateTime placedAt;

    // A no-argument constructor is required so Jackson (the JSON library)
    // can rebuild this object when a consumer reads it back off Kafka.
    public OrderPlacedEvent() {
    }

    public OrderPlacedEvent(Long orderId, String customerName, String productName,
                             Integer quantity, BigDecimal totalPrice, OrderStatus status,
                             LocalDateTime placedAt) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.productName = productName;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.status = status;
        this.placedAt = placedAt;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public LocalDateTime getPlacedAt() {
        return placedAt;
    }

    public void setPlacedAt(LocalDateTime placedAt) {
        this.placedAt = placedAt;
    }

    @Override
    public String toString() {
        return "OrderPlacedEvent{" +
                "orderId=" + orderId +
                ", customerName='" + customerName + '\'' +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", totalPrice=" + totalPrice +
                ", status=" + status +
                ", placedAt=" + placedAt +
                '}';
    }
}

