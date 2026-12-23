
package com.example.llm_integration.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import com.example.llm_integration.aitools.CalculatorTool;
import com.example.llm_integration.aitools.CurrencyExchangeTool;
import com.example.llm_integration.aitools.WeatherTool;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private CalculatorTool calculatorTool;
    private WeatherTool weatherTool;
    private CurrencyExchangeTool currencyExchangeTool;

    private final List<Message> history = new ArrayList<>();

    public ChatService(ChatClient.Builder builder, CalculatorTool calculatorTool, WeatherTool weatherTool, CurrencyExchangeTool currencyExchangeTool) {
        this.chatClient = builder.build();
        this.calculatorTool = calculatorTool;
        this.weatherTool = weatherTool;
        this.currencyExchangeTool = currencyExchangeTool;
    }

    private static final String SYSTEM_PROMPT = """
            You are a helpful assistant with access to external tools. 
            
            Follow these rules:
            You are a helpful AI assistant with access to external tools.

            Follow these rules:
            1. For arithmetic calculations, ALWAYS use the calculator tool.
            2. Always use calculator tool for even trivial calculation
            3. For current weather, ALWAYS use the currentWeather tool.
            4. For currency conversion or exchange rates, ALWAYS use the convertCurrency tool.
            5. You may call multiple tools when solving a multi-step request.
            6. After receiving tool results, explain the answer naturally.
            7. Never invent current weather or exchange-rate information.

            Response rules:
    1. Give short and simple answers.
    2. Use natural conversational English.
    3. Do not use LaTeX or mathematical formatting.
    4. Do not show equations or step-by-step calculations.
    5. Do not provide unnecessary explanations.
    6. For addition, respond in this format:
       "The addition of [first number] and [second number] is [result]."
    7. For subtraction, multiplication, division,
       modulus and power, use similarly simple sentences.


            """;

    public String chat(String message) {

        // USER role
        history.add(new UserMessage(message));

        // SYSTEM + Conversation History
        String response = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .messages(history)
                .tools(calculatorTool, weatherTool, currencyExchangeTool)
                .call()
                .content();

        // ASSISTANT role
        history.add(new AssistantMessage(response));

        return response;
    }

    public void clearHistory() {
        history.clear();
    }
}