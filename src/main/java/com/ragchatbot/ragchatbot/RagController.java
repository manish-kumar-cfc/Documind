package com.ragchatbot.ragchatbot;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final GeminiService geminiService;

    public RagController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @PostMapping("/ask")
    public Object askQuestion(
            @RequestBody Map<String, String> request) {

        String documentId = request.get("documentId");
        String question = request.get("question");

        if (documentId == null || question == null
                || documentId.isBlank() || question.isBlank()) {

            return Map.of(
                    "error",
                    "Please provide both documentId and question."
            );
        }

        return geminiService.answerFromDocument(
                documentId, question);
    }
}