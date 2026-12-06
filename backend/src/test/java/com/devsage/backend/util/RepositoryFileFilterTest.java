package com.devsage.backend.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryFileFilterTest {

    @Test
    void shouldIncludeSupportedProgrammingLanguages() {
        assertTrue(RepositoryFileFilter.isSupportedFile("App.java"));
        assertTrue(RepositoryFileFilter.isSupportedFile("app.py"));
        assertTrue(RepositoryFileFilter.isSupportedFile("index.ts"));
        assertTrue(RepositoryFileFilter.isSupportedFile("App.jsx"));
        assertTrue(RepositoryFileFilter.isSupportedFile("main.go"));
    }

    @Test
    void shouldIncludeConfigurationAndDocumentationFiles() {
        assertTrue(RepositoryFileFilter.isSupportedFile("README.md"));
        assertTrue(RepositoryFileFilter.isSupportedFile("config.json"));
        assertTrue(RepositoryFileFilter.isSupportedFile("application.yaml"));
        assertTrue(RepositoryFileFilter.isSupportedFile("pom.xml"));
    }

    @Test
    void shouldIncludeSpecialFiles() {
        assertTrue(RepositoryFileFilter.isSupportedFile("Dockerfile"));
        assertTrue(RepositoryFileFilter.isSupportedFile("Makefile"));
        assertTrue(RepositoryFileFilter.isSupportedFile("Jenkinsfile"));
    }

    @Test
    void shouldExcludeGeneratedAndDependencyDirectories() {
        assertFalse(RepositoryFileFilter.isSupportedFile(
                "node_modules/react/index.js"
        ));

        assertFalse(RepositoryFileFilter.isSupportedFile(
                "build/generated/App.java"
        ));

        assertFalse(RepositoryFileFilter.isSupportedFile(
                "target/classes/App.class"
        ));

        assertFalse(RepositoryFileFilter.isSupportedFile(
                ".git/config"
        ));
    }

    @Test
    void shouldExcludeUnsupportedFileTypes() {
        assertFalse(RepositoryFileFilter.isSupportedFile("image.png"));
        assertFalse(RepositoryFileFilter.isSupportedFile("application.exe"));
        assertFalse(RepositoryFileFilter.isSupportedFile("archive.zip"));
    }

    @Test
    void shouldRejectInvalidPaths() {
        assertFalse(RepositoryFileFilter.isSupportedFile(null));
        assertFalse(RepositoryFileFilter.isSupportedFile(""));
        assertFalse(RepositoryFileFilter.isSupportedFile("   "));
    }
}