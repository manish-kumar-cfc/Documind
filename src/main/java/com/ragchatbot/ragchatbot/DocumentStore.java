package com.ragchatbot.ragchatbot;

import java.util.List;
import java.util.UUID;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DocumentStore {

    private final JdbcTemplate jdbcTemplate;
    private final EmbeddingService embeddingService;

    public DocumentStore(
            JdbcTemplate jdbcTemplate,
            EmbeddingService embeddingService) {

        this.jdbcTemplate = jdbcTemplate;
        this.embeddingService = embeddingService;
    }

    public String saveChunks(List<PageChunk> chunks) {

        String documentId = UUID.randomUUID().toString();

        for (PageChunk pageChunk : chunks) {

            String chunk = pageChunk.text();

            List<Float> embedding =
                    embeddingService.generateDocumentEmbedding(chunk);

            jdbcTemplate.update(
                    """
                    INSERT INTO document_chunks
                    (document_id, chunk_text, embedding, page_number)
                    VALUES (?, ?, CAST(? AS vector), ?)
                    """,
                    documentId,
                    chunk,
                    embedding.toString(),
                    pageChunk.pageNumber()
            );
        }

        return documentId;
    }

    public List<String> getChunks(String documentId) {

        return jdbcTemplate.queryForList(
                """
                SELECT chunk_text
                FROM document_chunks
                WHERE document_id = ?
                ORDER BY id
                """,
                String.class,
                documentId
        );
    }

    public List<RetrievedChunk> findRelevantChunks(
            String documentId,
            String question,
            int topK) {

        List<Float> queryEmbedding =
                embeddingService.generateQueryEmbedding(question);

        String vector = queryEmbedding.toString();

        return jdbcTemplate.query(
                """
                SELECT id, chunk_text, page_number
                FROM document_chunks
                WHERE document_id = ?
                ORDER BY embedding <=> CAST(? AS vector)
                LIMIT ?
                """,
                (resultSet, rowNumber) ->
                        new RetrievedChunk(
                                resultSet.getLong("id"),
                                resultSet.getString("chunk_text"),
                                resultSet.getInt("page_number")
                        ),
                documentId,
                vector,
                topK
        );
    }
}