package com.devsage.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubFileContentResponse(
        String name,
        String path,
        String sha,
        Long size,
        String type,
        String encoding,
        String content,

        @JsonProperty("html_url")
        String htmlUrl,

        @JsonProperty("download_url")
        String downloadUrl
) {}