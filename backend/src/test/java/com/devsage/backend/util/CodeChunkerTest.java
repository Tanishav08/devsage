package com.devsage.backend.util;

import com.devsage.backend.dto.response.CodeChunkResponse;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class CodeChunkerTest {

    @Test
    void shouldReturnSingleChunkForSmallFile() {

        String content = """
                public class UserService {
                    public void login() {}
                }
                """;

        List<CodeChunkResponse> chunks =
                CodeChunker.chunkFile("UserService.java", content);

        assertEquals(1, chunks.size());
        assertEquals(0, chunks.get(0).chunkIndex());
        assertEquals(1, chunks.get(0).startLine());
        assertEquals(4, chunks.get(0).endLine());
    }

    @Test
    void shouldSplitLargeFileIntoMultipleChunks() {

        String content = IntStream.rangeClosed(1, 250)
                .mapToObj(String::valueOf)
                .collect(Collectors.joining("\n"));

        List<CodeChunkResponse> chunks =
                CodeChunker.chunkFile("LargeFile.java", content);

        assertEquals(3, chunks.size());

        assertEquals(1, chunks.get(0).startLine());
        assertEquals(100, chunks.get(0).endLine());

        assertEquals(81, chunks.get(1).startLine());
        assertEquals(180, chunks.get(1).endLine());

        assertEquals(161, chunks.get(2).startLine());
        assertEquals(250, chunks.get(2).endLine());
    }

    @Test
    void shouldPreserveOverlappingLines() {

        String content = IntStream.rangeClosed(1, 150)
                .mapToObj(String::valueOf)
                .collect(Collectors.joining("\n"));

        List<CodeChunkResponse> chunks =
                CodeChunker.chunkFile("Test.java", content);

        assertEquals(2, chunks.size());

        assertTrue(chunks.get(0).content().contains("100"));
        assertTrue(chunks.get(1).content().contains("81"));
        assertTrue(chunks.get(1).content().contains("100"));
    }

    @Test
    void shouldReturnEmptyListForEmptyContent() {

        List<CodeChunkResponse> chunks =
                CodeChunker.chunkFile("Empty.java", "");

        assertTrue(chunks.isEmpty());
    }

    @Test
    void shouldRejectBlankFilePath() {

        assertThrows(
                IllegalArgumentException.class,
                () -> CodeChunker.chunkFile(" ", "some content")
        );
    }

    @Test
    void shouldHandleNullContent() {

        List<CodeChunkResponse> chunks =
                CodeChunker.chunkFile("Test.java", null);

        assertTrue(chunks.isEmpty());
    }
}