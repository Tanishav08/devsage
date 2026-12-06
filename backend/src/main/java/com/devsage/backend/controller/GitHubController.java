
package com.devsage.backend.controller;

import com.devsage.backend.dto.response.GitHubRepositoryResponse;
import com.devsage.backend.service.GitHubService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/github")
public class GitHubController {

    private final GitHubService gitHubService;

    public GitHubController(GitHubService gitHubService) {
        this.gitHubService = gitHubService;
    }

    @GetMapping("/repos/{owner}/{repositoryName}")
    public ResponseEntity<GitHubRepositoryResponse> getRepository(
            @PathVariable String owner,
            @PathVariable String repositoryName
    ) {
        GitHubRepositoryResponse repository =
                gitHubService.getRepository(owner, repositoryName);

        return ResponseEntity.ok(repository);
    }
}
