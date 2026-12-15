package com.example.fishfinderapplication.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

/**
 * Settings for the Google Gemini API. Bound from {@code gemini.*} in application.properties.
 *
 * @param baseUrl     Gemini API root URL
 * @param apiKey      API key (from the GEMINI_API_KEY environment variable); blank disables the assistant
 * @param model       model name used in the generateContent call
 * @param readTimeout response timeout; longer than other APIs because text generation is slow
 */
@ConfigurationProperties(prefix = "gemini")
public record GeminiProperties(
        @DefaultValue("https://generativelanguage.googleapis.com") String baseUrl,
        @DefaultValue("") String apiKey,
        @DefaultValue("gemini-3.5-flash-lite") String model,
        @DefaultValue("30s") Duration readTimeout
) {

    /**
     * Checks whether an API key is set.
     *
     * @return true if an API key has been provided
     */
    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }
}
