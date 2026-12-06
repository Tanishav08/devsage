
package com.devsage.backend.dto.response;

import java.util.List;

public record GitHubTreeResponse(
        String sha,
        List<GitHubTreeEntryResponse> tree,
        Boolean truncated
) {}
