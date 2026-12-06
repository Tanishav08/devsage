package com.devsage.backend.dto.response;

import java.util.List;
import java.util.UUID;

public record RepositoryFilesResponse(
        UUID repositoryId,
        String repositoryName,
        Integer totalEligibleFiles,
        Integer returnedFiles,
        List<RepositoryFileResponse> files
) {}