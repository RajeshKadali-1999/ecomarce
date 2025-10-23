package com.example.inventory.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.example.inventory.dto.InventoryEvent;
import com.example.inventory.model.Inventory;
import com.example.inventory.repo.InventoryRepository;
import com.example.product.dto.ProductEvent;

@Service
public class InventoryService {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private KafkaTemplate<String, InventoryEvent> kafkaTemplate;

    public boolean reserveStock(Long productId, int qty) {
        Inventory inv = inventoryRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not in inventory"));
        if (inv.getAvailableStock() < qty) return false;
        inv.setAvailableStock(inv.getAvailableStock() - qty);
        inv.setReservedStock(inv.getReservedStock() + qty);
        inventoryRepository.save(inv);

        kafkaTemplate.send("inventory-events", new InventoryEvent(productId, qty, "RESERVED"));
        return true;
    }

    public void releaseStock(Long productId, int qty) {
        Inventory inv = inventoryRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not in inventory"));
        inv.setReservedStock(inv.getReservedStock() - qty);
        inv.setAvailableStock(inv.getAvailableStock() + qty);
        inventoryRepository.save(inv);

        kafkaTemplate.send("inventory-events", new InventoryEvent(productId, qty, "RELEASED"));
    }

    public void addStock(Long productId, int qty) {
        Inventory inv = inventoryRepository.findById(productId)
                .orElse(new Inventory());
        inv.setProductId(productId);
        inv.setAvailableStock(inv.getAvailableStock() + qty);
        inventoryRepository.save(inv);

        if (inv.getAvailableStock() < 5) {
            kafkaTemplate.send("inventory-events", new InventoryEvent(productId, qty, "LOW_STOCK"));
        }
    }

    // Kafka listener for Product DEACTIVATED
    @KafkaListener(topics = "product-events", groupId = "inventory-group")
    public void handleProductEvent(ProductEvent event) {
        if ("DEACTIVATED".equals(event.getEventType())) {
            Inventory inv = inventoryRepository.findById(event.getProductId()).orElse(null);
            if (inv != null) inv.setAvailableStock(0); // mark unavailable
        }
    }
}

