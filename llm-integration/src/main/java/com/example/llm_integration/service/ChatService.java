
package com.example.llm_integration.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service // Service layer to handle chat interactions and manage the class by Spring's dependency injection
public class ChatService {

    private final ChatClient chatClient; // Spring AI provides ChatClient as a high-level API for communicating with an LLM

    // Constructor Injection
    public ChatService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    // Generate response using OpenRouter
    public String generateResponse(String prompt) {

        String response = chatClient.prompt() // start building a prompt for the LLM
                .user(prompt) // set the user's input as the prompt
                .call() // send the prompt to the LLM and get the response
                .content(); // extract the content of the response from the LLM

        return response;
    }
}

/*
The flow is:

ChatService → ChatClient → OpenRouter → NVIDIA Nemotron → Response 
*/