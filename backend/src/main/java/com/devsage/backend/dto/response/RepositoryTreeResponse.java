package com.devsage.backend.dto.response;

import java.util.List;
import java.util.UUID;

public record RepositoryTreeResponse(
        UUID repositoryId,
        String repositoryName,
        String githubUrl,
        String treeSha,
        List<GitHubTreeEntryResponse> files,
        Boolean truncated
) {}