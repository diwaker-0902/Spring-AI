package com.example.llm_integration.aitools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class WeatherTool {

    private final RestClient restClient;
    private final String apiKey;

    public WeatherTool(
            RestClient.Builder builder,
            @Value("${WEATHER_API_KEY}") String apiKey) {

        this.restClient = builder
                .baseUrl("https://api.openweathermap.org")
                .build();

        this.apiKey = apiKey;
    }

    @Tool(description = "Get the current weather of a city.")
    public String currentWeather(
            @ToolParam(description = "Name of the city") String city) {

        System.out.println("Weather tool called for: " + city);

        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/data/2.5/weather")
                        .queryParam("q", city + ",IN")
                        .queryParam("appid", apiKey)
                        .queryParam("units", "metric")
                        .build())
                .retrieve()
                .body(String.class);
    }
}