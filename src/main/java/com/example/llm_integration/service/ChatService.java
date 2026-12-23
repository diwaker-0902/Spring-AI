
package com.example.llm_integration.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.stereotype.Service;

import com.example.llm_integration.aitools.CalculatorTool;
import com.example.llm_integration.aitools.CurrencyExchangeTool;
import com.example.llm_integration.aitools.WeatherTool;

import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final CalculatorTool calculatorTool;
    private final WeatherTool weatherTool;
    private final CurrencyExchangeTool currencyExchangeTool;

    private final List<Message> history = new ArrayList<>();

    public ChatService(
            ChatClient.Builder builder,
            CalculatorTool calculatorTool,
            WeatherTool weatherTool,
            CurrencyExchangeTool currencyExchangeTool) {

        this.chatClient = builder.build();
        this.calculatorTool = calculatorTool;
        this.weatherTool = weatherTool;
        this.currencyExchangeTool = currencyExchangeTool;
    }

    private static final String SYSTEM_PROMPT = """
            You are a helpful assistant with access to external tools.

            Follow these rules:
            1. For arithmetic calculations, ALWAYS use the calculator tool.
            2. Always use calculator tool for even trivial calculations.
            3. For current weather, ALWAYS use the currentWeather tool.
            4. For currency conversion, ALWAYS use the convertCurrency tool.
            5. You may call multiple tools when solving a multi-step request.
            6. After receiving tool results, explain the answer naturally.
            7. Never invent current weather or exchange-rate information.

            Response rules:
            1. Give short and simple answers.
            2. Use natural conversational English.
            3. Do not use LaTeX or mathematical formatting.
            4. Do not show equations or step-by-step calculations.
            5. Do not provide unnecessary explanations.
            """;

    public Flux<String> chat(String message) {

        history.add(new UserMessage(message));

        StringBuilder fullResponse = new StringBuilder();

        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .messages(history)
                .tools(calculatorTool, weatherTool, currencyExchangeTool)
                .call()
                .content()
                .doOnNext(fullResponse::append)
                .doOnComplete(() -> {
                    history.add(
                        new AssistantMessage(fullResponse.toString())
                    );
                });
    }

    public void clearHistory() {
        history.clear();
    }
}
