package com.example.fishfinderapplication.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.Optional;

/**
 * Response from Gemini's {@code generateContent} endpoint. Only the fields the app uses are mapped.
 *
 * @param candidates generated answers; the app uses the first one
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GeminiResponse(List<Candidate> candidates) {

    /**
     * One generated answer.
     *
     * @param content      the generated content; may be null if Gemini returned none
     * @param finishReason why Gemini stopped generating, e.g. "STOP"
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Candidate(Content content, String finishReason) {}

    /**
     * The answer's content.
     *
     * @param parts the pieces that make up the answer
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Content(List<Part> parts) {}

    /**
     * One piece of the answer.
     *
     * @param text the generated text
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Part(String text) {}

    /**
     * Finds the first non-blank text in the first candidate's answer.
     *
     * @return the text of the first candidate's first part, if Gemini returned any
     */
    public Optional<String> firstText() {
        if (candidates == null || candidates.isEmpty()) return Optional.empty();
        Candidate first = candidates.getFirst();
        if (first == null || first.content() == null || first.content().parts() == null) return Optional.empty();
        return first.content().parts().stream()
                .map(Part::text)
                .filter(t -> t != null && !t.isBlank())
                .findFirst();
    }
}
