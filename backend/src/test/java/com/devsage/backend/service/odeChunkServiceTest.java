package com.devsage.backend.service;

import com.devsage.backend.dto.response.RepositoryFileResponse;
import com.devsage.backend.dto.response.RepositoryFilesResponse;
import com.devsage.backend.dto.response.CodeChunkResponse;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class CodeChunkServiceTest {

    private final CodeChunkService codeChunkService =
            new CodeChunkService();

    @Test
    void shouldChunkMultipleRepositoryFiles() {

        RepositoryFileResponse file1 = new RepositoryFileResponse(
                UUID.randomUUID(),
                "devsage",
                "UserService.java",
                "src/UserService.java",
                "sha1",
                50L,
                "public class UserService {\n    public void login() {}\n}",
                "https://github.com/example/devsage"
        );

        RepositoryFileResponse file2 = new RepositoryFileResponse(
                UUID.randomUUID(),
                "devsage",
                "AuthService.java",
                "src/AuthService.java",
                "sha2",
                40L,
                "public class AuthService {\n    public void authenticate() {}\n}",
                "https://github.com/example/devsage"
        );

        RepositoryFilesResponse repositoryFiles =
                new RepositoryFilesResponse(
                        UUID.randomUUID(),
                        "devsage",
                        2,
                        2,
                        List.of(file1, file2)
                );

        List<CodeChunkResponse> chunks =
                codeChunkService.chunkRepositoryFiles(repositoryFiles);

        assertEquals(2, chunks.size());

        assertEquals("src/UserService.java", chunks.get(0).filePath());
        assertEquals("src/AuthService.java", chunks.get(1).filePath());
    }

    @Test
    void shouldSplitLargeFileIntoMultipleChunks() {

        String content = IntStream.rangeClosed(1, 250)
                .mapToObj(String::valueOf)
                .collect(Collectors.joining("\n"));

        RepositoryFileResponse file = new RepositoryFileResponse(
                UUID.randomUUID(),
                "devsage",
                "LargeFile.java",
                "src/LargeFile.java",
                "sha1",
                2000L,
                content,
                "https://github.com/example/devsage"
        );

        RepositoryFilesResponse repositoryFiles =
                new RepositoryFilesResponse(
                        UUID.randomUUID(),
                        "devsage",
                        1,
                        1,
                        List.of(file)
                );

        List<CodeChunkResponse> chunks =
                codeChunkService.chunkRepositoryFiles(repositoryFiles);

        assertEquals(3, chunks.size());
        assertEquals(0, chunks.get(0).chunkIndex());
        assertEquals(1, chunks.get(1).chunkIndex());
        assertEquals(2, chunks.get(2).chunkIndex());
    }

    @Test
    void shouldReturnEmptyListWhenRepositoryHasNoFiles() {

        RepositoryFilesResponse repositoryFiles =
                new RepositoryFilesResponse(
                        UUID.randomUUID(),
                        "devsage",
                        0,
                        0,
                        List.of()
                );

        List<CodeChunkResponse> chunks =
                codeChunkService.chunkRepositoryFiles(repositoryFiles);

        assertTrue(chunks.isEmpty());
    }
}