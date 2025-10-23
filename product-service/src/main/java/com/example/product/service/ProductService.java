package com.example.product.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.example.product.dto.ProductEvent;
import com.example.product.dto.ProductRequest;
import com.example.product.model.Product;
import com.example.product.repo.ProductRepository;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private KafkaTemplate<String, ProductEvent> kafkaTemplate;

    public Product addProduct(ProductRequest req) {
        Product p = new Product();
        p.setName(req.getName());
        p.setCategory(req.getCategory());
        p.setPrice(req.getPrice());
        p.setStatus("ACTIVE");
        return productRepository.save(p);
    }

    public Product updateProduct(Long id, ProductRequest req) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        if (!"ACTIVE".equals(existing.getStatus())) {
            throw new RuntimeException("Cannot update inactive product");
        }
        existing.setName(req.getName());
        existing.setCategory(req.getCategory());
        existing.setPrice(req.getPrice());
        return productRepository.save(existing);
    }

    public void deactivateProduct(Long id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        p.setStatus("INACTIVE");
        productRepository.save(p);

        kafkaTemplate.send("product-events", new ProductEvent(id, "DEACTIVATED"));
    }
}

