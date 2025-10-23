package com.example.product.dto;

public class ProductEvent {
    private Long productId;
    private String eventType; // DEACTIVATED
    public ProductEvent(Long productId, String eventType) {
        this.productId = productId;
        this.eventType = eventType;
        
        
    }
	public Long getProductId() {
		return productId;
	}
	public void setProductId(Long productId) {
		this.productId = productId;
	}
	public String getEventType() {
		return eventType;
	}
	public void setEventType(String eventType) {
		this.eventType = eventType;
	}
}
