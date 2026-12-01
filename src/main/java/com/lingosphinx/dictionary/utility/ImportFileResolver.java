package com.lingosphinx.dictionary.utility;

import com.lingosphinx.dictionary.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class ImportFileResolver {

    private final Path basePath;

    public ImportFileResolver(@Value("${lingosphinx.import.base-path}") String basePath) {
        this.basePath = Path.of(basePath).toAbsolutePath().normalize();
    }

    /**
     * Resolves {basePath}/{source}. The normalized path must stay inside the base path
     * to prevent path traversal, since the source comes from the request.
     */
    public Path resolve(String source) {
        var path = basePath.resolve(source).normalize();
        if (!path.startsWith(basePath) || !Files.isRegularFile(path)) {
            throw new ResourceNotFoundException("Import file not found: " + path);
        }
        return path;
    }
}
