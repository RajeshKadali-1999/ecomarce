package com.example.inventory.dto;

public class InventoryEvent {
    private Long productId;
    private int quantity;
    private String eventType; // RESERVED, RELEASED, LOW_STOCK
    public InventoryEvent(Long productId, int quantity, String eventType) {
        this.productId = productId;
        this.quantity = quantity;
        this.eventType = eventType;
    }
}
