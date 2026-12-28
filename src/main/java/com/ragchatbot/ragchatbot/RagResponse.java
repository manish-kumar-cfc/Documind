package com.ragchatbot.ragchatbot;

import java.util.List;

public record RagResponse(
        String answer,
        List<Source> sources
) {
    public record Source(
            long chunkId,
            int pageNumber,
            String text
    ) {}
}