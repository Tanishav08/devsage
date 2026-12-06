
package com.devsage.backend.service;

import com.devsage.backend.dto.request.CreateRepositoryRequest;
import com.devsage.backend.dto.response.RepositoryResponse;
import com.devsage.backend.entity.ConnectedRepository;
import com.devsage.backend.entity.User;
import com.devsage.backend.repository.ConnectedRepositoryRepository;
import com.devsage.backend.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.devsage.backend.exception.RepositoryNotFoundException;
import com.devsage.backend.dto.response.GitHubContentResponse;
import com.devsage.backend.dto.response.GitHubRepositoryResponse;
import com.devsage.backend.dto.response.GitHubTreeEntryResponse;
import com.devsage.backend.dto.response.GitHubTreeResponse;
import com.devsage.backend.util.GitHubRepositoryCoordinates;
import com.devsage.backend.util.GitHubUrlParser;
import com.devsage.backend.dto.response.RepositoryContentsResponse;
import java.util.List;
import java.util.UUID;
import com.devsage.backend.dto.response.RepositoryTreeResponse;
import com.devsage.backend.dto.response.RepositoryFileResponse;
import com.devsage.backend.dto.response.GitHubFileContentResponse;
import java.nio.charset.StandardCharsets;
import com.devsage.backend.util.RepositoryFileFilter;
import java.util.Base64;
import com.devsage.backend.dto.response.RepositoryFilesResponse;
import com.devsage.backend.dto.response.CodeChunkResponse;
import com.devsage.backend.dto.response.GitHubBlobResponse;


@Service
public class RepositoryService {

    private final ConnectedRepositoryRepository repository;
    private final UserRepository userRepository;
    private final GitHubService gitHubService;
    private final CodeChunkService codeChunkService;

    private RepositoryFileResponse getRepositoryFileFromBlob(
        ConnectedRepository connectedRepository,
        GitHubRepositoryCoordinates coordinates,
        GitHubTreeEntryResponse entry
) {
    GitHubBlobResponse githubBlob =
            gitHubService.getFileBlob(
                    coordinates.owner(),
                    coordinates.repositoryName(),
                    entry.sha()
            );

    if (!"base64".equalsIgnoreCase(githubBlob.encoding())
            || githubBlob.content() == null
            || githubBlob.content().isBlank()) {
        throw new IllegalStateException(
                "File content is unavailable or uses an unsupported encoding"
        );
    }

    String decodedContent = new String(
            Base64.getMimeDecoder().decode(githubBlob.content()),
            StandardCharsets.UTF_8
    );

    String fileName = entry.path().substring(
            entry.path().lastIndexOf('/') + 1
    );

    String htmlUrl = connectedRepository.getGithubUrl()
            + "/blob/"
            + connectedRepository.getDefaultBranch()
            + "/"
            + entry.path();

    return new RepositoryFileResponse(
            connectedRepository.getId(),
            connectedRepository.getName(),
            fileName,
            entry.path(),
            githubBlob.sha(),
            githubBlob.size(),
            decodedContent,
            htmlUrl
    );
}

    public RepositoryService(
            ConnectedRepositoryRepository repository,
            UserRepository userRepository,
            GitHubService gitHubService,
            CodeChunkService codeChunkService
    ) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.gitHubService = gitHubService;
        this.codeChunkService = codeChunkService;
    }

    @Transactional(readOnly = true)
    public List<RepositoryResponse> getRepositories(UUID userId) {

        List<ConnectedRepository> repositories =
                repository.findAllByUserId(userId);

        return repositories.stream()
                .map(repo -> new RepositoryResponse(
        repo.getId(),
        repo.getName(),
        repo.getGithubUrl(),
        repo.getDescription(),
        repo.getGithubRepositoryId(),
        repo.getLanguage(),
        repo.getStars(),
        repo.getForks(),
        repo.getDefaultBranch(),
        repo.getIsPrivate(),
        repo.getCreatedAt()
))
                .toList();
    }

    @Transactional
public RepositoryResponse createRepository(
        UUID userId,
        CreateRepositoryRequest request
) {
    User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

    String githubUrl = request.githubUrl()
            .trim()
            .replaceAll("/+$", "");

    if (repository.existsByUserIdAndGithubUrlIgnoreCase(userId, githubUrl)) {
        throw new IllegalArgumentException(
                "This repository is already connected to your account"
        );
    }

    // Step 1: Extract owner and repository name from the URL
    GitHubRepositoryCoordinates coordinates =
            GitHubUrlParser.parse(githubUrl);

    // Step 2: Verify that the repository exists on GitHub
    GitHubRepositoryResponse githubRepository =
            gitHubService.getRepository(
                    coordinates.owner(),
                    coordinates.repositoryName()
            );

    // Step 3: Store the verified GitHub repository details
    ConnectedRepository connectedRepository = new ConnectedRepository();

// Basic repository information
connectedRepository.setName(githubRepository.name());
connectedRepository.setGithubUrl(githubRepository.htmlUrl());
connectedRepository.setDescription(githubRepository.description());

// Additional GitHub metadata
connectedRepository.setGithubRepositoryId(githubRepository.id());
connectedRepository.setLanguage(githubRepository.language());
connectedRepository.setStars(githubRepository.stars());
connectedRepository.setForks(githubRepository.forks());
connectedRepository.setDefaultBranch(githubRepository.defaultBranch());
connectedRepository.setIsPrivate(githubRepository.isPrivate());

// Associate repository with the logged-in user
connectedRepository.setUser(user);

    ConnectedRepository savedRepository = repository.save(connectedRepository);

    return new RepositoryResponse(
        savedRepository.getId(),
        savedRepository.getName(),
        savedRepository.getGithubUrl(),
        savedRepository.getDescription(),
        savedRepository.getGithubRepositoryId(),
        savedRepository.getLanguage(),
        savedRepository.getStars(),
        savedRepository.getForks(),
        savedRepository.getDefaultBranch(),
        savedRepository.getIsPrivate(),
        savedRepository.getCreatedAt()
);
}
    @Transactional
    public void deleteRepository(UUID userId, UUID repositoryId) {

        ConnectedRepository connectedRepository =
                repository.findByIdAndUserId(repositoryId, userId)
                    .orElseThrow(() ->
                            new RepositoryNotFoundException(
                                    "Repository not found"
                            )
                    );

        repository.delete(connectedRepository);
    }


@Transactional
public RepositoryResponse refreshRepository(
        UUID userId,
        UUID repositoryId
) {
    // Step 1: Find the repository and verify ownership
    ConnectedRepository connectedRepository =
            repository.findByIdAndUserId(repositoryId, userId)
                    .orElseThrow(() ->
                            new RepositoryNotFoundException(
                                    "Repository not found"
                            )
                    );

    // Step 2: Extract owner and repository name from stored GitHub URL
    GitHubRepositoryCoordinates coordinates =
            GitHubUrlParser.parse(connectedRepository.getGithubUrl());

    // Step 3: Fetch the latest information from GitHub
    GitHubRepositoryResponse githubRepository =
            gitHubService.getRepository(
                    coordinates.owner(),
                    coordinates.repositoryName()
            );

    // Step 4: Update the existing database entity
    connectedRepository.setName(githubRepository.name());
    connectedRepository.setGithubUrl(githubRepository.htmlUrl());
    connectedRepository.setDescription(githubRepository.description());

    connectedRepository.setGithubRepositoryId(githubRepository.id());
    connectedRepository.setLanguage(githubRepository.language());
    connectedRepository.setStars(githubRepository.stars());
    connectedRepository.setForks(githubRepository.forks());
    connectedRepository.setDefaultBranch(githubRepository.defaultBranch());
    connectedRepository.setIsPrivate(githubRepository.isPrivate());

    // Step 5: Save the updated entity
    ConnectedRepository updatedRepository =
            repository.save(connectedRepository);

    // Step 6: Return the updated repository details
    return new RepositoryResponse(
            updatedRepository.getId(),
            updatedRepository.getName(),
            updatedRepository.getGithubUrl(),
            updatedRepository.getDescription(),
            updatedRepository.getGithubRepositoryId(),
            updatedRepository.getLanguage(),
            updatedRepository.getStars(),
            updatedRepository.getForks(),
            updatedRepository.getDefaultBranch(),
            updatedRepository.getIsPrivate(),
            updatedRepository.getCreatedAt()
    );
}

@Transactional(readOnly = true)
public RepositoryContentsResponse getRepositoryContents(
        UUID userId,
        UUID repositoryId
) {
    // Step 1: Find the repository and verify ownership
    ConnectedRepository connectedRepository =
            repository.findByIdAndUserId(repositoryId, userId)
                    .orElseThrow(() ->
                            new RepositoryNotFoundException(
                                    "Repository not found"
                            )
                    );

    // Step 2: Extract GitHub owner and repository name
    GitHubRepositoryCoordinates coordinates =
            GitHubUrlParser.parse(connectedRepository.getGithubUrl());

    // Step 3: Fetch files and folders from GitHub
    List<GitHubContentResponse> contents =
            gitHubService.getRepositoryContents(
                    coordinates.owner(),
                    coordinates.repositoryName()
            );

    // Step 4: Build DevSage's API response
    return new RepositoryContentsResponse(
            connectedRepository.getId(),
            connectedRepository.getName(),
            connectedRepository.getGithubUrl(),
            contents
    );
}
@Transactional(readOnly = true)
public RepositoryTreeResponse getRepositoryTree(
        UUID userId,
        UUID repositoryId
) {
    ConnectedRepository connectedRepository =
            repository.findByIdAndUserId(repositoryId, userId)
                    .orElseThrow(() ->
                            new RepositoryNotFoundException("Repository not found")
                    );

    String defaultBranch = connectedRepository.getDefaultBranch();

    if (defaultBranch == null || defaultBranch.isBlank()) {
        throw new IllegalArgumentException(
                "Repository default branch is not available. Refresh repository metadata first."
        );
    }

    GitHubRepositoryCoordinates coordinates =
            GitHubUrlParser.parse(connectedRepository.getGithubUrl());

    // Fetch the complete repository tree from GitHub
    GitHubTreeResponse githubTree =
            gitHubService.getRepositoryTree(
                    coordinates.owner(),
                    coordinates.repositoryName(),
                    defaultBranch
            );

    // Keep only supported source code, configuration and documentation files
    List<GitHubTreeEntryResponse> filteredFiles =
        githubTree.tree().stream()
                .filter(entry -> "blob".equals(entry.type()))
                .filter(entry ->
                        RepositoryFileFilter.isSupportedFile(entry.path())
                )
                .filter(entry ->
                        RepositoryFileFilter.isWithinSizeLimit(entry.size())
                )
                .toList();

    return new RepositoryTreeResponse(
            connectedRepository.getId(),
            connectedRepository.getName(),
            connectedRepository.getGithubUrl(),
            githubTree.sha(),
            filteredFiles,
            githubTree.truncated()
    );
}
@Transactional(readOnly = true)
public RepositoryFileResponse getRepositoryFile(
        UUID userId,
        UUID repositoryId,
        String filePath
) {
    ConnectedRepository connectedRepository =
            repository.findByIdAndUserId(repositoryId, userId)
                    .orElseThrow(() ->
                            new RepositoryNotFoundException("Repository not found")
                    );

    GitHubRepositoryCoordinates coordinates =
            GitHubUrlParser.parse(connectedRepository.getGithubUrl());

    GitHubFileContentResponse githubFile =
            gitHubService.getFileContent(
                    coordinates.owner(),
                    coordinates.repositoryName(),
                    filePath
            );

    if (!"base64".equalsIgnoreCase(githubFile.encoding())
            || githubFile.content() == null
            || githubFile.content().isBlank()) {
        throw new IllegalStateException(
                "File content is unavailable or uses an unsupported encoding"
        );
    }

    String decodedContent = new String(
            Base64.getMimeDecoder().decode(githubFile.content()),
            StandardCharsets.UTF_8
    );

    return new RepositoryFileResponse(
            connectedRepository.getId(),
            connectedRepository.getName(),
            githubFile.name(),
            githubFile.path(),
            githubFile.sha(),
            githubFile.size(),
            decodedContent,
            githubFile.htmlUrl()
    );
}
@Transactional(readOnly = true)
public RepositoryFilesResponse getRepositoryFiles(
        UUID userId,
        UUID repositoryId
) {
    // Step 1: Verify repository ownership
    ConnectedRepository connectedRepository =
            repository.findByIdAndUserId(repositoryId, userId)
                    .orElseThrow(() ->
                            new RepositoryNotFoundException("Repository not found")
                    );

    // Step 2: Get the filtered repository tree
    RepositoryTreeResponse repositoryTree =
            getRepositoryTree(userId, repositoryId);

    // Step 3: Select at most 5 eligible files
    List<GitHubTreeEntryResponse> eligibleFiles =
            repositoryTree.files().stream()
                    .limit(5)
                    .toList();

    // Step 4: Retrieve file contents using Git Blob SHAs
    GitHubRepositoryCoordinates coordinates =
            GitHubUrlParser.parse(connectedRepository.getGithubUrl());

    List<RepositoryFileResponse> files =
            eligibleFiles.stream()
                    .map(entry -> getRepositoryFileFromBlob(
                            connectedRepository,
                            coordinates,
                            entry
                    ))
                    .toList();

    // Step 5: Return the batch response
    return new RepositoryFilesResponse(
            connectedRepository.getId(),
            connectedRepository.getName(),
            repositoryTree.files().size(),
            files.size(),
            files
    );
}
@Transactional(readOnly = true)
public List<CodeChunkResponse> getRepositoryChunks(
        UUID userId,
        UUID repositoryId
) {
    RepositoryFilesResponse repositoryFiles =
            getRepositoryFiles(userId, repositoryId);

    return codeChunkService.chunkRepositoryFiles(repositoryFiles);
}
    
}
