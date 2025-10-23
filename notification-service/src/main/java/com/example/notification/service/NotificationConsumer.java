package com.example.notification.service;

import com.example.common.events.OrderPlacedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
public class NotificationConsumer {
	private static final Logger log = LoggerFactory.getLogger(NotificationConsumer.class);

	@KafkaListener(topics = "orders.placed", groupId = "notification-service", containerFactory = "kafkaListenerContainerFactory")
	public void onOrder(@Payload OrderPlacedEvent event) {
		log.info("[Notification] EMAIL -> To: {} | Order: {} | Amount: {} | Items: {}", event.getUserEmail(),
				event.getOrderId(), event.getTotalAmount(), event.getItems() == null ? 0 : event.getItems().size());
	}
}
