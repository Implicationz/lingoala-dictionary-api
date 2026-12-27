package com.lingosphinx.dictionary.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lingosphinx.dictionary.domain.LanguageCode;
import com.lingosphinx.dictionary.dto.LexemeDto;
import com.lingosphinx.dictionary.dto.LexiconImportDto;
import com.lingosphinx.dictionary.exception.ResourceNotFoundException;
import com.lingosphinx.dictionary.mapper.LexiconImportMapper;
import com.lingosphinx.dictionary.repository.LexiconRepository;
import com.lingosphinx.dictionary.utility.ImportFileResolver;
import com.lingosphinx.dictionary.utility.JsonLinesChunkReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
@Slf4j
public class LexiconImportServiceImpl implements LexiconImportService {

    private static final int CHUNK_SIZE = 500;

    private final ImportFileResolver importFileResolver;
    private final ObjectMapper objectMapper;
    private final LexiconImportMapper lexiconImportMapper;
    private final LexiconRepository lexiconRepository;
    private final LexiconImporter lexiconImporter;

    @Override
    public LexiconImportDto create(LexiconImportDto lexiconImportDto) {
        var lexiconImport = lexiconImportMapper.toEntity(lexiconImportDto);
        var language = LanguageCode.valueOf(lexiconImport.getTarget());
        var lexicon = lexiconRepository.findByLanguage(language)
                .orElseThrow(() -> new ResourceNotFoundException("Lexicon not found with language: " + language));
        var file = importFileResolver.resolve(lexiconImport.getSource());
        var imported = new AtomicLong();
        var skipped = new AtomicLong();

        // Each chunk is committed in its own transaction (see LexiconImporter) so a multi-GB file never runs in one transaction.
        JsonLinesChunkReader.readInChunks(file, objectMapper, LexemeDto.class, CHUNK_SIZE, chunk -> {
            long importedInChunk = lexiconImporter.importChunk(lexicon, chunk);
            imported.addAndGet(importedInChunk);
            skipped.addAndGet(chunk.size() - importedInChunk);
        });

        log.info("LexiconImport {} finished: imported {}, skipped {} existing", file, imported.get(), skipped.get());
        return lexiconImportDto;
    }
}
