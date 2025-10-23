package com.example.inventory.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Inventory {
    @Id
    private Long productId;

    private int availableStock;
    private int reservedStock;
	public Long getProductId() {
		return productId;
	}
	public void setProductId(Long productId) {
		this.productId = productId;
	}
	public int getAvailableStock() {
		return availableStock;
	}
	public void setAvailableStock(int availableStock) {
		this.availableStock = availableStock;
	}
	public int getReservedStock() {
		return reservedStock;
	}
	public void setReservedStock(int reservedStock) {
		this.reservedStock = reservedStock;
	}
    
    
}
