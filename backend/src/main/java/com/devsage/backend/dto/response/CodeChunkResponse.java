package com.devsage.backend.dto.response;

public record CodeChunkResponse(
        String filePath,
        int chunkIndex,
        int startLine,
        int endLine,
        String content
) {}