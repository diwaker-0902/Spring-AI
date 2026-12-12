package com.example.llm_integration.dto;

public class ChatResponse {

    private String answer;

    public ChatResponse(String answer) {
        this.answer = answer;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }
}

/*
Why DTOs?
- ChatRequest: Defines what data our API expects from the client.
- ChatResponse: Defines what data our API sends back.
*/