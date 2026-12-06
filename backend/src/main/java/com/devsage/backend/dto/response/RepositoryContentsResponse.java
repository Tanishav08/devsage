
package com.devsage.backend.dto.response;

import java.util.List;
import java.util.UUID;

public record RepositoryContentsResponse(
        UUID repositoryId,
        String repositoryName,
        String githubUrl,
        List<GitHubContentResponse> contents
) {}
