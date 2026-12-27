package com.lingosphinx.dictionary.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lingosphinx.dictionary.dto.DictionaryEntryDto;
import com.lingosphinx.dictionary.dto.DictionaryImportDto;
import com.lingosphinx.dictionary.exception.ResourceNotFoundException;
import com.lingosphinx.dictionary.mapper.DictionaryImportMapper;
import com.lingosphinx.dictionary.repository.DictionaryRepository;
import com.lingosphinx.dictionary.utility.ImportFileResolver;
import com.lingosphinx.dictionary.utility.JsonLinesChunkReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
@Slf4j
public class DictionaryImportServiceImpl implements DictionaryImportService {

    private static final int CHUNK_SIZE = 500;

    private final ImportFileResolver importFileResolver;
    private final ObjectMapper objectMapper;
    private final DictionaryImportMapper dictionaryImportMapper;
    private final DictionaryRepository dictionaryRepository;
    private final DictionaryImporter dictionaryImporter;

    @Override
    public DictionaryImportDto create(DictionaryImportDto dictionaryImportDto) {
        var dictionaryImport = dictionaryImportMapper.toEntity(dictionaryImportDto);
        var dictionary = dictionaryRepository.findByName(dictionaryImport.getTarget())
                .orElseThrow(() -> new ResourceNotFoundException("Dictionary not found with name: " + dictionaryImport.getTarget()));
        var file = importFileResolver.resolve(dictionaryImport.getSource());
        var imported = new AtomicLong();
        var skipped = new AtomicLong();

        // Each chunk is committed in its own transaction (see DictionaryImporter). Re-running the import is safe:
        // headwords and entries that already exist are skipped.
        JsonLinesChunkReader.readInChunks(file, objectMapper, DictionaryEntryDto.class, CHUNK_SIZE, chunk -> {
            long importedInChunk = dictionaryImporter.importChunk(dictionary, chunk);
            imported.addAndGet(importedInChunk);
            skipped.addAndGet(chunk.size() - importedInChunk);
        });

        log.info("DictionaryImport {} finished: imported {}, skipped {} existing", file, imported.get(), skipped.get());
        return dictionaryImportDto;
    }
}
