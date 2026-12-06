
package com.devsage.backend.service;

import com.devsage.backend.dto.response.GitHubRepositoryResponse;
import com.devsage.backend.exception.GitHubRepositoryNotFoundException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import com.devsage.backend.dto.response.GitHubContentResponse;
import java.util.List;
import com.devsage.backend.dto.response.GitHubTreeResponse;
import com.devsage.backend.dto.response.GitHubFileContentResponse;
import com.devsage.backend.exception.GitHubRateLimitException;
import java.util.Locale;
import com.devsage.backend.dto.response.GitHubBlobResponse;



@Service
public class GitHubService {

    private final RestClient restClient;

   private boolean isRateLimitResponse(
        HttpClientErrorException exception
) {
    String remainingRequests = exception.getResponseHeaders() == null
            ? null
            : exception.getResponseHeaders()
                    .getFirst("X-RateLimit-Remaining");

    String responseBody = exception.getResponseBodyAsString();

    if (responseBody == null) {
        responseBody = "";
    }

    responseBody = responseBody.toLowerCase(Locale.ROOT);

    return "0".equals(remainingRequests)
            || responseBody.contains("rate limit exceeded")
            || responseBody.contains("secondary rate limit");
}

    public GitHubService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader(
                        "Accept",
                        "application/vnd.github+json"
                )
                .build();
    }

    public GitHubRepositoryResponse getRepository(
            String owner,
            String repositoryName
    ) {
        try {
            return restClient.get()
                    .uri("/repos/{owner}/{repo}", owner, repositoryName)
                    .retrieve()
                    .body(GitHubRepositoryResponse.class);

        } catch (HttpClientErrorException.NotFound exception) {
            throw new GitHubRepositoryNotFoundException(
                    "GitHub repository not found or not accessible"
            );
        }
    }

public List<GitHubContentResponse> getRepositoryContents(
        String owner,
        String repositoryName
) {
    try {
        GitHubContentResponse[] contents = restClient.get()
                .uri("/repos/{owner}/{repo}/contents", owner, repositoryName)
                .retrieve()
                .body(GitHubContentResponse[].class);

        return contents == null
                ? List.of()
                : List.of(contents);

    } catch (HttpClientErrorException.NotFound exception) {
        throw new GitHubRepositoryNotFoundException(
                "GitHub repository or contents not found"
        );
    }
}
public GitHubTreeResponse getRepositoryTree(
        String owner,
        String repositoryName,
        String branch
) {
    try {
        return restClient.get()
                .uri(
                    "/repos/{owner}/{repo}/git/trees/{branch}?recursive=1",
                    owner,
                    repositoryName,
                    branch
                )
                .retrieve()
                .body(GitHubTreeResponse.class);

    } catch (HttpClientErrorException.NotFound exception) {
        throw new GitHubRepositoryNotFoundException(
            "GitHub repository tree not found"
        );
    }
}
public GitHubFileContentResponse getFileContent(
        String owner,
        String repositoryName,
        String filePath
) {
    try {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/repos/{owner}/{repo}/contents")
                        .path("/")
                        .path(filePath)
                        .build(owner, repositoryName)
                )
                .retrieve()
                .body(GitHubFileContentResponse.class);

    } catch (HttpClientErrorException.TooManyRequests exception) {

        System.out.println("GitHub rate-limit headers: "
        + exception.getResponseHeaders());

System.out.println("GitHub rate-limit response: "
        + exception.getResponseBodyAsString());

        String retryAfter = exception.getResponseHeaders() == null
        ? null
        : exception.getResponseHeaders().getFirst("Retry-After");

throw new GitHubRateLimitException(
        "GitHub API is temporarily unavailable. Please try again later.",
        retryAfter
);

    } catch (HttpClientErrorException.Forbidden exception) {

        System.out.println("GitHub rate-limit headers: "
        + exception.getResponseHeaders());

System.out.println("GitHub rate-limit response: "
        + exception.getResponseBodyAsString());

        if (isRateLimitResponse(exception)) {
            String retryAfter = exception.getResponseHeaders() == null
            ? null
            : exception.getResponseHeaders().getFirst("Retry-After");

            throw new GitHubRateLimitException(
                    "GitHub API rate limit reached. Please try again later.",
                    retryAfter
            );
        }

        throw exception;

    } catch (HttpClientErrorException.NotFound exception) {

        throw new GitHubRepositoryNotFoundException(
                "GitHub repository or file not found"
        );
    }
}
public GitHubBlobResponse getFileBlob(
        String owner,
        String repositoryName,
        String sha
) {
    try {
        return restClient.get()
                .uri(
                        "/repos/{owner}/{repo}/git/blobs/{sha}",
                        owner,
                        repositoryName,
                        sha
                )
                .retrieve()
                .body(GitHubBlobResponse.class);

    } catch (HttpClientErrorException.NotFound exception) {
        throw new GitHubRepositoryNotFoundException(
                "GitHub repository or file blob not found"
        );

    } catch (HttpClientErrorException.TooManyRequests exception) {
        String retryAfter = exception.getResponseHeaders() == null
                ? null
                : exception.getResponseHeaders().getFirst("Retry-After");

        throw new GitHubRateLimitException(
                "GitHub API is temporarily unavailable. Please try again later.",
                retryAfter
        );

    } catch (HttpClientErrorException.Forbidden exception) {
        if (isRateLimitResponse(exception)) {
            String retryAfter = exception.getResponseHeaders() == null
                    ? null
                    : exception.getResponseHeaders().getFirst("Retry-After");

            throw new GitHubRateLimitException(
                    "GitHub API is temporarily unavailable. Please try again later.",
                    retryAfter
            );
        }

        throw exception;
    }
}

}
