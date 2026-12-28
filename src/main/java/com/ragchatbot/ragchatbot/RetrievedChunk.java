package com.ragchatbot.ragchatbot;

public record RetrievedChunk(
        long id,
        String text,
        int pageNumber
) {}