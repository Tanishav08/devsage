
package com.devsage.backend.util;

import java.net.URI;
import java.util.regex.Pattern;

public final class GitHubUrlParser {

    private static final Pattern VALID_OWNER =
            Pattern.compile("[A-Za-z0-9-]+");

    private static final Pattern VALID_REPOSITORY =
            Pattern.compile("[A-Za-z0-9_.-]+");

    private GitHubUrlParser() {
    }

    public static GitHubRepositoryCoordinates parse(String githubUrl) {

        URI uri = URI.create(githubUrl.trim());

        if (!"https".equalsIgnoreCase(uri.getScheme())
                || !"github.com".equalsIgnoreCase(uri.getHost())
                || uri.getUserInfo() != null
                || uri.getPort() != -1
                || uri.getQuery() != null
                || uri.getFragment() != null) {
            throw new IllegalArgumentException(
                    "Invalid GitHub repository URL"
            );
        }

        String path = uri.getPath();

        if (path == null) {
            throw new IllegalArgumentException(
                    "Invalid GitHub repository URL"
            );
        }

        String[] segments = path.split("/");

        if (segments.length != 3
                || !segments[0].isEmpty()) {
            throw new IllegalArgumentException(
                    "URL must point directly to a GitHub repository"
            );
        }

        String owner = segments[1];
        String repository = segments[2];

        if (repository.endsWith(".git")) {
            repository = repository.substring(
                    0,
                    repository.length() - 4
            );
        }

        if (!VALID_OWNER.matcher(owner).matches()
                || !VALID_REPOSITORY.matcher(repository).matches()
                || repository.equals(".")
                || repository.equals("..")) {
            throw new IllegalArgumentException(
                    "Invalid GitHub repository URL"
            );
        }

        return new GitHubRepositoryCoordinates(owner, repository);
    }
}
