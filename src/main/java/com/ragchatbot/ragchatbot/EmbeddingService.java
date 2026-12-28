
package com.ragchatbot.ragchatbot;

import java.util.List;

import org.springframework.stereotype.Service;

import com.google.genai.Client;
import com.google.genai.types.ContentEmbedding;
import com.google.genai.types.EmbedContentConfig;
import com.google.genai.types.EmbedContentResponse;

@Service
public class EmbeddingService {

    private final Client client;

    public EmbeddingService() {
        String apiKey = System.getenv("GEMINI_API_KEY");

        this.client = Client.builder()
                .apiKey(apiKey)
                .build();
    }

    public List<Float> generateDocumentEmbedding(String text) {
        return generateEmbedding(text, "RETRIEVAL_DOCUMENT");
    }

    public List<Float> generateQueryEmbedding(String text) {
        return generateEmbedding(text, "RETRIEVAL_QUERY");
    }

    private List<Float> generateEmbedding(String text, String taskType) {

        EmbedContentConfig config = EmbedContentConfig.builder()
                .taskType(taskType)
                .outputDimensionality(768)
                .build();

        EmbedContentResponse response =
                client.models.embedContent(
                        "gemini-embedding-001",
                        text,
                        config
                );

        ContentEmbedding embedding =
                response.embeddings().orElseThrow().get(0);

        return embedding.values().orElseThrow();
    }
}
