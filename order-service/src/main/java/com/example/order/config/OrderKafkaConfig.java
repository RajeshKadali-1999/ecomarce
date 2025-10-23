package com.example.order.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrderKafkaConfig {
    @Bean
    public NewTopic ordersPlacedTopic(){
        return new NewTopic("orders.placed",1,(short)1);
    }
}
