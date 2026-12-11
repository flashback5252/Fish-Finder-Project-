package com.example.fishfinderapplication.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * REST controller for the AI fishing assistant.
 * Acts as a server-side proxy for the Gemini AI API to keep the API key hidden from browser users.
 */
@RestController
@RequestMapping("/api/chat")
public class AssistantController {

    @Value("${gemini.api-key:}")
    private String apiKey;

    private final RestClient restClient = RestClient.create();

    /**
     * Request record for chat interactions with the AI assistant.
     *
     * @param question the user's fishing-related question
     * @param creekContext optional context about a specific creek or water body
     */
    public record ChatRequest(String question, String creekContext) {}

    /**
     * Response record containing the AI assistant's reply.
     *
     * @param reply the AI-generated response to the user's question
     */
    public record ChatResponse(String reply) {}

    /**
     * Processes a chat request and returns an AI-generated response about fishing.
     * POST /api/chat
     *
     * @param req the chat request containing the user's question and optional creek context
     * @return a chat response with the AI's answer
     */
    @PostMapping
    public ChatResponse askAnglerAssistant(@RequestBody ChatRequest req) {
        if (apiKey == null || apiKey.isBlank()) {
            return new ChatResponse("Gemini API key is not configured on the server yet.");
        }

        String prompt = """
            You are Fish Finder AI, a concise fishing assistant for Montgomery County, PA trout anglers.
            Answer in 2-3 short sentences. Use this live creek context if relevant: %s
            User question: %s
            """.formatted(req.creekContext() == null ? "None selected" : req.creekContext(), req.question());

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=" + apiKey;
        var body = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt))))
        );

        var response = restClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);

        try {
            var candidates = (List<?>) response.get("candidates");
            var first = (Map<?, ?>) candidates.get(0);
            var content = (Map<?, ?>) first.get("content");
            var parts = (List<?>) content.get("parts");
            var text = (String) ((Map<?, ?>) parts.get(0)).get("text");
            return new ChatResponse(text);
        } catch (Exception e) {
            return new ChatResponse("Sorry, I couldn't parse a response right now. Try again in a moment.");
        }
    }
}