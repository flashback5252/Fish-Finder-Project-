package com.example.fishfinderapplication.controller;

import com.example.fishfinderapplication.service.AssistantService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoint for the AI fishing assistant.
 * The browser calls this instead of Gemini directly so the API key stays on the server.
 */
@RestController
@RequestMapping("/api/chat")
public class AssistantController {

    private final AssistantService assistantService;

    /**
     * Creates the controller.
     *
     * @param assistantService the service that answers fishing questions
     */
    public AssistantController(AssistantService assistantService) {
        this.assistantService = assistantService;
    }

    /**
     * Request body for POST /api/chat.
     *
     * @param question     the user's fishing-related question
     * @param creekContext optional live conditions for the selected creek
     */
    public record ChatRequest(String question, String creekContext) {}

    /**
     * Response body for POST /api/chat.
     *
     * @param reply the AI-generated answer
     */
    public record ChatResponse(String reply) {}

    /**
     * POST /api/chat — answers a fishing question. Errors are handled by GlobalExceptionHandler.
     *
     * @param req the question and optional creek context
     * @return the assistant's answer
     */
    @PostMapping
    public ChatResponse askAnglerAssistant(@RequestBody ChatRequest req) {
        return new ChatResponse(assistantService.ask(req.question(), req.creekContext()));
    }
}
