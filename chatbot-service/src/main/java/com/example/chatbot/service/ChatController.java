package com.example.chatbot.service;

import com.example.chatbot.service.ChatGptService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatGptService chatGptService;

    public ChatController(ChatGptService chatGptService) {
        this.chatGptService = chatGptService;
    }

    @PostMapping(produces = MediaType.TEXT_PLAIN_VALUE)
    public Mono<String> chat(@RequestBody ChatRequest req) {
        String safePrompt = sanitize(req.getPrompt());
        return chatGptService.ask(safePrompt);
    }

    private String sanitize(String prompt) {
        return prompt.replaceAll("\\d{12,}", "[REDACTED]"); // hide long numbers
    }

    public static class ChatRequest {
        @NotBlank
        private String prompt;

        public String getPrompt() { return prompt; }
        public void setPrompt(String prompt) { this.prompt = prompt; }
    }

    // Optional GET for quick browser check
    @GetMapping
    public String status() {
        return "Chat service is running!";
    }
}
