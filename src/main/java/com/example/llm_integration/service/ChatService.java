
package com.example.llm_integration.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChatService {

    private final ChatClient chatClient;

    private final List<Message> history = new ArrayList<>();

    public ChatService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    private static final String SYSTEM_PROMPT = """
            You are a funny ai chatbot and you reply everything scarsactically.
            """;

    public Flux<String> chat(String message) {

        // USER role
        history.add(new UserMessage(message));

        // Create a Buffer to store the streamed response
        StringBuilder fullResponse = new StringBuilder();

        // SYSTEM + Conversation History
        Flux<String> response = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .messages(history)
                // .user(message)
                // .call() this gives the whole response object, but we only need the content of the assistant's message
                .stream()  // this gives a stream of tokens
                .content()
                .doOnNext(token -> {
                    // Append each token to the full response
                    fullResponse.append(token);
                })
                .doOnComplete(() -> {
                    // Once the stream is complete, add the full response to the history
                    history.add(new AssistantMessage(fullResponse.toString()));
                });

        // ASSISTANT role
        // history.add(new AssistantMessage(response));

        return response;
    }

    // public void clearHistory() {
    //     history.clear();
    // }
}