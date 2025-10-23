package com.example.order.dtos;

public class OrderEvent {
    private Long orderId;
    private String eventType; // PLACED, CONFIRMED, CANCELLED
    public OrderEvent(Long orderId, String eventType) {
        this.orderId = orderId;
        this.eventType = eventType;
    }
}
