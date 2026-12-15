package com.example.fishfinderapplication.service;

import com.example.fishfinderapplication.client.GeminiClient;
import com.example.fishfinderapplication.exception.ExternalServiceException;
import com.example.fishfinderapplication.exception.ServiceUnavailableException;
import org.springframework.stereotype.Service;

/**
 * Builds the angling-assistant prompt, validates the question and asks Gemini for an answer.
 */
@Service
public class AssistantService {

    /** Longest question accepted, to keep prompts (and API cost) bounded. */
    public static final int MAX_QUESTION_LENGTH = 1000;

    private static final String PROMPT_TEMPLATE = """
            You are Fish Finder AI, a concise fishing assistant for Montgomery County, PA trout anglers.
            Answer in 2-3 short sentences. Use this live creek context if relevant: %s
            User question: %s
            """;

    private final GeminiClient geminiClient;

    /**
     * Creates the service.
     *
     * @param geminiClient the client used to call Gemini
     */
    public AssistantService(GeminiClient geminiClient) {
        this.geminiClient = geminiClient;
    }

    /**
     * Answers a fishing question, optionally using live conditions for the selected creek.
     *
     * @param question     the user's question (required, at most {@value #MAX_QUESTION_LENGTH} characters)
     * @param creekContext live conditions for the selected creek, or null
     * @return the assistant's answer
     * @throws IllegalArgumentException     if the question is blank or too long (400)
     * @throws ServiceUnavailableException  if no Gemini API key is configured (503)
     * @throws ExternalServiceException     if Gemini returns no usable answer (502)
     */
    public String ask(String question, String creekContext) {
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("Question must not be empty.");
        }
        if (question.length() > MAX_QUESTION_LENGTH) {
            throw new IllegalArgumentException("Question is too long (max " + MAX_QUESTION_LENGTH + " characters).");
        }
        if (!geminiClient.isConfigured()) {
            throw new ServiceUnavailableException("The AI assistant is not configured on the server (GEMINI_API_KEY is missing).");
        }

        String context = (creekContext == null || creekContext.isBlank()) ? "None selected" : creekContext;
        String prompt = PROMPT_TEMPLATE.formatted(context, question.strip());

        var response = geminiClient.generateContent(prompt);
        if (response == null) {
            throw new ExternalServiceException("The AI assistant returned an empty response. Try again in a moment.");
        }
        return response.firstText()
                .orElseThrow(() -> new ExternalServiceException("The AI assistant couldn't answer that right now. Try again in a moment."));
    }
}
