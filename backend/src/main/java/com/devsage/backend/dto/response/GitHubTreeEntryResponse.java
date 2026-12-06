
package com.devsage.backend.dto.response;

public record GitHubTreeEntryResponse(
        String path,
        String type,
        String sha,
        Long size,
        String mode
) {}
