package com.devsage.backend.dto.response;

import java.util.UUID;

public record RepositoryFileResponse(
        UUID repositoryId,
        String repositoryName,
        String fileName,
        String filePath,
        String sha,
        Long size,
        String content,
        String htmlUrl
) {}