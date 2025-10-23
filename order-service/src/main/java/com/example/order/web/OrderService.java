package com.example.order.web;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.example.inventory.service.InventoryService;
import com.example.order.dtos.OrderEvent;
import com.example.order.dtos.OrderItemDTO;
import com.example.order.dtos.OrderRequest;
import com.example.order.model.Order;
import com.example.order.model.OrderItem;
import com.example.order.repo.OrderRepository;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Lazy
    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public Order placeOrder(OrderRequest request) {
        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setStatus("PENDING_PAYMENT");

        List<OrderItem> items = new ArrayList<>();
        for (OrderItemDTO item : request.getItems()) {
            boolean reserved = inventoryService.reserveStock(item.getProductId(), item.getQuantity());
            if (!reserved) {
                items.forEach(i -> inventoryService.releaseStock(i.getProductId(), i.getQuantity()));
                order.setStatus("FAILED_OUT_OF_STOCK");
                orderRepository.save(order);
                return order;
            }
            OrderItem oi = new OrderItem();
            oi.setProductId(item.getProductId());
            oi.setQuantity(item.getQuantity());
            items.add(oi);
        }
        order.setItems(items);
        orderRepository.save(order);

        kafkaTemplate.send("order-events", new OrderEvent(order.getId(), "PLACED"));
        return order;
    }

    public Order confirmPayment(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus("CONFIRMED");
        orderRepository.save(order);
        kafkaTemplate.send("order-events", new OrderEvent(order.getId(), "CONFIRMED"));
        return order;
    }

    public Order cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        if ("PENDING_PAYMENT".equals(order.getStatus()) || "CONFIRMED".equals(order.getStatus())) {
            for (OrderItem item : order.getItems()) {
                inventoryService.releaseStock(item.getProductId(), item.getQuantity());
            }
            order.setStatus("CANCELLED");
            orderRepository.save(order);
        }
        kafkaTemplate.send("order-events", new OrderEvent(order.getId(), "CANCELLED"));
        return order;
    }
    
    public List<Order> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId);
    }
}
