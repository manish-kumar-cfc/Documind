package com.ragchatbot.ragchatbot;

import java.util.List;

import org.springframework.stereotype.Service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

@Service
public class GeminiService {

    private final Client client;
    private final DocumentStore documentStore;

    public GeminiService(DocumentStore documentStore) {

        String apiKey = System.getenv("GEMINI_API_KEY");

        this.client = Client.builder()
                .apiKey(apiKey)
                .build();

        this.documentStore = documentStore;
    }

    public String generateResponse(String prompt) {

        GenerateContentResponse response =
                client.models.generateContent(
                        "gemini-3.5-flash-lite",
                        prompt,
                        null
                );

        return response.text();
    }

    public RagResponse answerFromDocument(
            String documentId,
            String question) {

        List<RetrievedChunk> relevantChunks =
                documentStore.findRelevantChunks(
                        documentId, question, 4);

        if (relevantChunks.isEmpty()) {
            return new RagResponse(
                    "I couldn't find relevant information "
                            + "in the uploaded document.",
                    List.of()
            );
        }

        StringBuilder context = new StringBuilder();

        for (int i = 0; i < relevantChunks.size(); i++) {

            RetrievedChunk chunk = relevantChunks.get(i);

            context.append("[Source ")
                    .append(i + 1)
                    .append(" | PDF Page ")
                    .append(chunk.pageNumber())
                    .append("]\n")
                    .append(chunk.text())
                    .append("\n\n");
        }

        String prompt = """
                You are a document-based AI assistant.

                Answer the user's question using ONLY the
                information in the provided document context.

                Rules:
                1. Do not use outside knowledge.
                2. If the answer is unavailable, say so.
                3. Cite supporting passages using [Source 1],
                   [Source 2], etc.
                4. Do not invent source references.

                Document Context:
                %s

                User Question:
                %s

                Answer:
                """.formatted(context, question);

        String answer = generateResponse(prompt);

        List<RagResponse.Source> sources =
                relevantChunks.stream()
                        .map(chunk -> new RagResponse.Source(
                                chunk.id(),
                                chunk.pageNumber(),
                                chunk.text()
                        ))
                        .toList();

        return new RagResponse(answer, sources);
    }
}