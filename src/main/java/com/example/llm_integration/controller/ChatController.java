
package com.example.llm_integration.controller;

import org.springframework.web.bind.annotation.*;

import com.example.llm_integration.dto.ChatRequest;
import com.example.llm_integration.dto.ChatResponse;
import com.example.llm_integration.service.ChatService;

@RestController
@RequestMapping("/api/chat") // POST http://localhost:8080/api/chat
public class ChatController {

    private final ChatService chatService;

    // Constructor Injection
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    // POST API
    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {

        String answer = chatService.generateResponse(request.getPrompt());

        return new ChatResponse(answer);
    }
}
