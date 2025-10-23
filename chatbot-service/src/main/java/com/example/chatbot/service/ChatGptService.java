package com.example.chatbot.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Service
public class ChatGptService {

    private final WebClient webClient;
    private final String model;

    public ChatGptService(@Value("${chatgpt.api.base-url}") String baseUrl,
                          @Value("${chatgpt.api.model}") String model,
                          @Value("${chatgpt.api.key}") String apiKey) {
    	
    	 if (apiKey == null || apiKey.isBlank()) {
    	        System.err.println("❌ API key not loaded from application.yml!");
    	    } else {
    	        System.out.println("✅ API key loaded successfully (starts with): " + apiKey.substring(0, 7) + "...");
    	    }
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .build();
        this.model = model;
    }

    public Mono<String> ask(String prompt) {
        Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(Map.of("role", "user", "content", prompt))
        );

        return webClient.post()
                .uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map.class)
                .map(resp -> extractContent(resp))
                .onErrorResume(ex -> Mono.just("Sorry, I couldn't process the response: " + ex.getMessage()));
    }

    private String extractContent(Map<String, Object> resp) {
        try {
            List<Map<String,Object>> choices = (List<Map<String,Object>>) resp.get("choices");
            if (choices != null && !choices.isEmpty()) {
                Map<String,Object> first = choices.get(0);
                Map<String,Object> message = (Map<String,Object>) first.get("message");
                return (String) message.get("content");
            }
        } catch (Exception ex) {
            // log if needed
        }
        return "Sorry, I couldn't process the response.";
    }
}
