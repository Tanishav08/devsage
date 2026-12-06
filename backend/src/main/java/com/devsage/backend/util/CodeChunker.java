package com.devsage.backend.util;

import com.devsage.backend.dto.response.CodeChunkResponse;

import java.util.ArrayList;
import java.util.List;

public final class CodeChunker {

    private static final int MAX_CHUNK_LINES = 100;
    private static final int OVERLAP_LINES = 20;

    private CodeChunker() {}

    public static List<CodeChunkResponse> chunkFile(
            String filePath,
            String content
    ) {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path is required");
        }

        if (content == null || content.isBlank()) {
            return List.of();
        }

        String[] lines = content.split("\\R", -1);

        List<CodeChunkResponse> chunks = new ArrayList<>();

        int start = 0;
        int chunkIndex = 0;

        while (start < lines.length) {

            int end = Math.min(
                    start + MAX_CHUNK_LINES,
                    lines.length
            );

            String chunkContent = String.join(
                    "\n",
                    java.util.Arrays.copyOfRange(lines, start, end)
            );

            chunks.add(new CodeChunkResponse(
                    filePath,
                    chunkIndex,
                    start + 1,
                    end,
                    chunkContent
            ));

            chunkIndex++;

            if (end == lines.length) {
                break;
            }

            start = end - OVERLAP_LINES;
        }

        return chunks;
    }
}