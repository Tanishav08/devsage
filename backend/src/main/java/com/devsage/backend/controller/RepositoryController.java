
package com.devsage.backend.controller;

import com.devsage.backend.dto.request.CreateRepositoryRequest;
import com.devsage.backend.dto.response.RepositoryResponse;
import com.devsage.backend.service.RepositoryService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.devsage.backend.dto.response.RepositoryContentsResponse;
import com.devsage.backend.dto.response.RepositoryTreeResponse;
import com.devsage.backend.dto.response.RepositoryFileResponse;
import com.devsage.backend.dto.response.RepositoryFilesResponse;
import com.devsage.backend.dto.response.CodeChunkResponse;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/repositories")
public class RepositoryController {

    private final RepositoryService repositoryService;

    public RepositoryController(
            RepositoryService repositoryService
    ) {
        this.repositoryService = repositoryService;
    }

    // Get all repositories belonging to the logged-in user
    @GetMapping
    public ResponseEntity<List<RepositoryResponse>> getRepositories(
            @AuthenticationPrincipal UUID userId
    ) {

        List<RepositoryResponse> repositories =
                repositoryService.getRepositories(userId);

        return ResponseEntity.ok(repositories);
    }

    // Connect a new GitHub repository
    @PostMapping
    public ResponseEntity<RepositoryResponse> createRepository(
            @Valid @RequestBody CreateRepositoryRequest request,
            @AuthenticationPrincipal UUID userId
    ) {

        RepositoryResponse response =
                repositoryService.createRepository(userId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    @DeleteMapping("/{repositoryId}")
    public ResponseEntity<Void> deleteRepository(
            @PathVariable UUID repositoryId,
          @AuthenticationPrincipal UUID userId
    ) {
        repositoryService.deleteRepository(userId, repositoryId);

        return ResponseEntity.noContent().build();
    }

    // Refresh GitHub metadata for an existing repository
    @PostMapping("/{repositoryId}/refresh")
    public ResponseEntity<RepositoryResponse> refreshRepository(
            @PathVariable UUID repositoryId,
            @AuthenticationPrincipal UUID userId
    ) {

        RepositoryResponse response =
                repositoryService.refreshRepository(userId, repositoryId);

        return ResponseEntity.ok(response);
    }
    // Get files and folders from a connected GitHub repository
@GetMapping("/{repositoryId}/contents")
public ResponseEntity<RepositoryContentsResponse> getRepositoryContents(
        @PathVariable UUID repositoryId,
        @AuthenticationPrincipal UUID userId
) {

    RepositoryContentsResponse response =
            repositoryService.getRepositoryContents(userId, repositoryId);

    return ResponseEntity.ok(response);
}
@GetMapping("/{repositoryId}/tree")
public ResponseEntity<RepositoryTreeResponse> getRepositoryTree(
        @PathVariable UUID repositoryId,
        @AuthenticationPrincipal UUID userId
) {
    RepositoryTreeResponse response =
            repositoryService.getRepositoryTree(userId, repositoryId);

    return ResponseEntity.ok(response);
}
@GetMapping("/{repositoryId}/file")
public ResponseEntity<RepositoryFileResponse> getRepositoryFile(
        @PathVariable UUID repositoryId,
        @RequestParam String path,
        @AuthenticationPrincipal UUID userId
) {
    RepositoryFileResponse response =
            repositoryService.getRepositoryFile(
                    userId,
                    repositoryId,
                    path
            );

    return ResponseEntity.ok(response);
}
@GetMapping("/{repositoryId}/files")
public ResponseEntity<RepositoryFilesResponse> getRepositoryFiles(
        @PathVariable UUID repositoryId,
        @AuthenticationPrincipal UUID userId
) {
    RepositoryFilesResponse response =
            repositoryService.getRepositoryFiles(userId, repositoryId);

    return ResponseEntity.ok(response);
}
@GetMapping("/{repositoryId}/chunks")
public ResponseEntity<List<CodeChunkResponse>> getRepositoryChunks(
        @PathVariable UUID repositoryId,
        @AuthenticationPrincipal UUID userId
) {
    List<CodeChunkResponse> chunks =
            repositoryService.getRepositoryChunks(userId, repositoryId);

    return ResponseEntity.ok(chunks);
}
}
