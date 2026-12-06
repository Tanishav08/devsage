
package com.devsage.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubContentResponse(

        String name,

        String path,

        String type,

        Long size,

        @JsonProperty("html_url")
        String htmlUrl

) {}
