package com.example.fishfinderapplication.client;

import java.util.List;

/**
 * Request body for Gemini's {@code generateContent} endpoint (only the fields the app sends).
 *
 * @param contents the conversation turns; the app sends a single user turn
 */
public record GeminiRequest(List<Content> contents) {

    /**
     * One conversation turn.
     *
     * @param parts the pieces of text that make up the turn
     */
    public record Content(List<Part> parts) {}

    /**
     * One piece of a turn; the app only sends text.
     *
     * @param text the text to send
     */
    public record Part(String text) {}

    /**
     * Builds a request containing a single text prompt.
     *
     * @param prompt the full prompt text
     * @return the request body
     */
    public static GeminiRequest ofPrompt(String prompt) {
        return new GeminiRequest(List.of(new Content(List.of(new Part(prompt)))));
    }
}
