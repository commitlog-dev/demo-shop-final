package com.demo.order;

import java.time.LocalDateTime;

/** 주문 상태가 바뀔 때마다 남기는 기록 한 줄(order_history). */
public class OrderHistory {

    private final Long orderId;
    private final String status;
    private final LocalDateTime createdAt;

    public OrderHistory(Long orderId, String status, LocalDateTime createdAt) {
        this.orderId = orderId;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
