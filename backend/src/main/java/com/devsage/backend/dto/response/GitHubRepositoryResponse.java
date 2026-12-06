
package com.devsage.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubRepositoryResponse(

        Long id,

        String name,

        @JsonProperty("full_name")
        String fullName,

        @JsonProperty("private")
        Boolean isPrivate,

        String description,

        @JsonProperty("html_url")
        String htmlUrl,

        String language,

        @JsonProperty("stargazers_count")
        Integer stars,

        @JsonProperty("forks_count")
        Integer forks,

        @JsonProperty("default_branch")
        String defaultBranch

) {}
