package com.devsage.backend.service;

import com.devsage.backend.dto.response.CodeChunkResponse;
import com.devsage.backend.dto.response.RepositoryFileResponse;
import com.devsage.backend.dto.response.RepositoryFilesResponse;
import com.devsage.backend.util.CodeChunker;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CodeChunkService {

    public List<CodeChunkResponse> chunkRepositoryFiles(
            RepositoryFilesResponse repositoryFiles
    ) {
        return repositoryFiles.files().stream()
                .map(this::chunkFile)
                .flatMap(List::stream)
                .toList();
    }

    private List<CodeChunkResponse> chunkFile(
            RepositoryFileResponse file
    ) {
        return CodeChunker.chunkFile(
                file.filePath(),
                file.content()
        );
    }
}