package com.devsage.backend.dto.response;

import java.time.Instant;
import java.util.UUID;

public record RepositoryResponse(
        UUID id,
        String name,
        String githubUrl,
        String description,
        Long githubRepositoryId,
        String language,
        Integer stars,
        Integer forks,
        String defaultBranch,
        Boolean isPrivate,
        Instant createdAt
) {
}