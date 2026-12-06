package com.devsage.backend.util;

import java.util.Set;

public final class RepositoryFileFilter {

    private RepositoryFileFilter() {}

    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of(
            "java", "kt", "kts",
            "js", "jsx", "ts", "tsx",
            "py", "go", "rs",
            "c", "h", "cpp", "hpp",
            "cs", "php", "rb", "swift",
            "sh", "sql",
            "html", "css", "scss",
            "json", "yaml", "yml",
            "toml", "xml", "md"
    );

    private static final Set<String> EXCLUDED_DIRECTORIES = Set.of(
            ".git",
            "node_modules",
            "vendor",
            "dist",
            "build",
            "out",
            "target",
            "coverage",
            ".next",
            ".venv",
            "venv",
            "Pods"
    );

    private static final Set<String> SUPPORTED_SPECIAL_FILES = Set.of(
            "dockerfile",
            "makefile",
            "jenkinsfile",
            ".gitignore",
            ".dockerignore"
    );
    private static final long MAX_FILE_SIZE_BYTES = 500 * 1024;

    public static boolean isSupportedFile(String path) {

        if (path == null || path.isBlank()) {
            return false;
        }

        String normalizedPath = path.replace("\\", "/");
        String[] segments = normalizedPath.split("/");

        for (String segment : segments) {
            if (EXCLUDED_DIRECTORIES.contains(segment.toLowerCase())) {
                return false;
            }
        }

        String fileName = segments[segments.length - 1].toLowerCase();

        if (SUPPORTED_SPECIAL_FILES.contains(fileName)) {
            return true;
        }

        int lastDot = fileName.lastIndexOf('.');

        if (lastDot == -1 || lastDot == fileName.length() - 1) {
            return false;
        }

        String extension = fileName.substring(lastDot + 1);

        return SUPPORTED_EXTENSIONS.contains(extension);
    }
    public static boolean isWithinSizeLimit(Long size) {
    return size != null
            && size > 0
            && size <= MAX_FILE_SIZE_BYTES;
}
}