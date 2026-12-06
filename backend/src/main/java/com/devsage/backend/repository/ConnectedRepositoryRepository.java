package com.devsage.backend.repository;

import com.devsage.backend.entity.ConnectedRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConnectedRepositoryRepository
        extends JpaRepository<ConnectedRepository, UUID> {

    List<ConnectedRepository> findAllByUserId(UUID userId);

    boolean existsByUserIdAndGithubUrlIgnoreCase(
            UUID userId,
            String githubUrl
    );

    Optional<ConnectedRepository> findByIdAndUserId(
            UUID id,
            UUID userId
    );
}