
package com.devsage.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateRepositoryRequest(

        @NotBlank(message = "Repository name is required")
        @Size(max = 255, message = "Repository name cannot exceed 255 characters")
        String name,

        @NotBlank(message = "GitHub URL is required")
        @Size(max = 2048, message = "GitHub URL cannot exceed 2048 characters")
        @Pattern(
                regexp = "^https://github\\.com/[A-Za-z0-9-]+/[A-Za-z0-9_.-]+/?(?:\\.git)?$",
                message = "Please provide a valid GitHub repository URL"
        )
        String githubUrl,

        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        String description

) {
}
