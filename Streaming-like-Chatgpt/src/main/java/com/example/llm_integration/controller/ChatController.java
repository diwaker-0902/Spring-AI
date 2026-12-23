
package com.example.llm_integration.controller;

import org.springframework.web.bind.annotation.*;
import com.example.llm_integration.service.ChatService;

import reactor.core.publisher.Flux;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/chat")
    public Flux<String> chat(@RequestBody String message) {
        return chatService.chat(message);
    }

    // @DeleteMapping
    // public void clearChat() {
        // chatService.clearHistory();
    // }
}