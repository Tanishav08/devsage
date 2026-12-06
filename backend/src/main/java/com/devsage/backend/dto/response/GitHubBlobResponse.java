package com.devsage.backend.dto.response;

public record GitHubBlobResponse(
        String sha,
        Long size,
        String nodeId,
        String encoding,
        String content
) {}