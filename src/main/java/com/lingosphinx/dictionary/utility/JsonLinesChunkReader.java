package com.lingosphinx.dictionary.utility;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class JsonLinesChunkReader {

    private JsonLinesChunkReader() {
    }

    /**
     * Streams a JSONL file (one JSON document per line) and hands the parsed values to the consumer
     * in chunks of chunkSize. The whole file is never held in memory. Blank lines are skipped.
     */
    public static <T> void readInChunks(Path file, ObjectMapper objectMapper, Class<T> type,
                                        int chunkSize, Consumer<List<T>> chunkConsumer) {
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            var chunk = new ArrayList<T>(chunkSize);
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                chunk.add(objectMapper.readValue(line, type));
                if (chunk.size() == chunkSize) {
                    chunkConsumer.accept(chunk);
                    chunk = new ArrayList<>(chunkSize);
                }
            }
            if (!chunk.isEmpty()) {
                chunkConsumer.accept(chunk);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read " + file, e);
        }
    }
}
