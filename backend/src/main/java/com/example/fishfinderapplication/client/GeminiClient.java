package com.example.fishfinderapplication.client;

import com.example.fishfinderapplication.config.GeminiProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Calls the Google Gemini API. The API key is attached as a default header by
 * {@code RestClientConfig.geminiRestClient}.
 * Docs: https://ai.google.dev/api/generate-content
 */
@Component
public class GeminiClient {

    private final RestClient restClient;
    private final GeminiProperties properties;

    /**
     * Creates the client.
     *
     * @param restClient the RestClient configured for the Gemini API
     * @param properties the Gemini settings (API key and model)
     */
    public GeminiClient(@Qualifier("geminiRestClient") RestClient restClient, GeminiProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    /**
     * Checks whether the assistant can be used.
     *
     * @return true if a Gemini API key is configured
     */
    public boolean isConfigured() {
        return properties.isConfigured();
    }

    /**
     * Sends a single text prompt to the configured model.
     *
     * @param prompt the full prompt text
     * @return Gemini's response (may contain no candidates, e.g. if the answer was blocked)
     */
    public GeminiResponse generateContent(String prompt) {
        return restClient.post()
                .uri("/v1beta/models/{model}:generateContent", properties.model())
                .contentType(MediaType.APPLICATION_JSON)
                .body(GeminiRequest.ofPrompt(prompt))
                .retrieve()
                .body(GeminiResponse.class);
    }
}
