
package com.example.llm_integration.aitools;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

@Component
public class CurrencyExchangeTool {

    private final RestClient restClient;
    private final String apiKey;
    private final ObjectMapper objectMapper;

    // Constructor
    public CurrencyExchangeTool(
            RestClient.Builder builder,
            @Value("${CURRENCY_EXCHANGE_API_KEY}") String apiKey) {

        this.restClient = builder
                .baseUrl("https://api.currencylayer.com")
                .build();

        this.apiKey = apiKey;
        this.objectMapper = new ObjectMapper();
    }

    @Tool(description = "Gets the latest exchange rate between two currencies.")
    public String getExchangeRate(

            @ToolParam(description = "Source currency code, for example INR")
            String sourceCurrency,

            @ToolParam(description = "Target currency code, for example USD")
            String targetCurrency) {

        System.out.println("Currency Exchange tool called");

        // 1. Validate input
        if (sourceCurrency == null || targetCurrency == null
                || sourceCurrency.isBlank() || targetCurrency.isBlank()) {

            return "Both source and target currency codes are required.";
        }

        // 2. Normalize currency codes
        final String fromCurrency = sourceCurrency.trim().toUpperCase(Locale.ROOT);
        final String toCurrency = targetCurrency.trim().toUpperCase(Locale.ROOT);

        System.out.println("Source Currency: " + fromCurrency);
        System.out.println("Target Currency: " + toCurrency);

        // 3. Same currency means exchange rate is 1
        if (fromCurrency.equals(toCurrency)) {
            return "1 " + fromCurrency + " = 1 " + toCurrency;
        }

        try {

            // 4. Build the currencies parameter.
            // CurrencyLayer uses USD as its base currency.
            StringBuilder currencies = new StringBuilder();

            if (!fromCurrency.equals("USD")) {
                currencies.append(fromCurrency);
            }

            if (!toCurrency.equals("USD")) {

                if (currencies.length() > 0) {
                    currencies.append(",");
                }

                currencies.append(toCurrency);
            }

            System.out.println("API Currency Parameter: " + currencies);

            // 5. Call CurrencyLayer API
            String response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/live")
                            .queryParam("access_key", apiKey)
                            .queryParam("currencies", currencies.toString())
                            .build())
                    .retrieve()
                    .body(String.class);

            // 6. Parse JSON response
            JsonNode json = objectMapper.readTree(response);

            // 7. Check API-level error
            if (!json.path("success").asBoolean()) {

                String errorMessage = json.path("error")
                        .path("info")
                        .asText("Unknown currency API error.");

                return "Currency API error: " + errorMessage;
            }

            // 8. Extract exchange rates
            JsonNode quotes = json.path("quotes");

            // USD is the base currency, so its rate is always 1
            double fromRate = fromCurrency.equals("USD")
                    ? 1.0
                    : quotes.path("USD" + fromCurrency).asDouble(0.0);

            double toRate = toCurrency.equals("USD")
                    ? 1.0
                    : quotes.path("USD" + toCurrency).asDouble(0.0);

            // 9. Validate rates
            if (fromRate == 0.0 || toRate == 0.0) {
                return "Exchange rate not available for these currencies.";
            }

            // 10. Calculate exchange rate
            double exchangeRate = toRate / fromRate;

            // 11. Return result
            return String.format(
                    Locale.US,
                    "1 %s = %.4f %s",
                    fromCurrency,
                    exchangeRate,
                    toCurrency
            );

        } catch (RestClientResponseException e) {

            System.err.println("Currency API HTTP Error: " + e.getStatusCode());
            System.err.println("API Response: " + e.getResponseBodyAsString());

            return "Currency API request failed: " + e.getResponseBodyAsString();

        } catch (Exception e) {

            e.printStackTrace();

            return "Unable to retrieve the exchange rate: " + e.getMessage();
        }
    }
}
