package com.lingosphinx.dictionary.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lingosphinx.dictionary.domain.Dictionary;
import com.lingosphinx.dictionary.domain.DictionaryEntry;
import com.lingosphinx.dictionary.domain.DictionaryHeadword;
import com.lingosphinx.dictionary.domain.Lexeme;
import com.lingosphinx.dictionary.dto.DictionaryEntryDto;
import com.lingosphinx.dictionary.dto.DictionaryImportDto;
import com.lingosphinx.dictionary.exception.ResourceNotFoundException;
import com.lingosphinx.dictionary.mapper.DictionaryEntryMapper;
import com.lingosphinx.dictionary.mapper.DictionaryImportMapper;
import com.lingosphinx.dictionary.repository.DictionaryEntryRepository;
import com.lingosphinx.dictionary.repository.DictionaryHeadwordRepository;
import com.lingosphinx.dictionary.repository.DictionaryRepository;
import com.lingosphinx.dictionary.repository.LexemeRepository;
import com.lingosphinx.dictionary.utility.ImportFileResolver;
import com.lingosphinx.dictionary.utility.JsonLinesChunkReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
@Slf4j
public class DictionaryImportServiceImpl implements DictionaryImportService {

    private static final int CHUNK_SIZE = 500;

    private final ImportFileResolver importFileResolver;
    private final ObjectMapper objectMapper;
    private final PlatformTransactionManager transactionManager;
    private final DictionaryImportMapper dictionaryImportMapper;
    private final DictionaryEntryMapper dictionaryEntryMapper;
    private final DictionaryRepository dictionaryRepository;
    private final DictionaryHeadwordRepository dictionaryHeadwordRepository;
    private final DictionaryEntryRepository dictionaryEntryRepository;
    private final LexemeRepository lexemeRepository;
    private final WordResolver wordResolver;

    @Override
    public DictionaryImportDto create(DictionaryImportDto dictionaryImportDto) {
        var dictionaryImport = dictionaryImportMapper.toEntity(dictionaryImportDto);
        var dictionary = dictionaryRepository.findByName(dictionaryImport.getTarget())
                .orElseThrow(() -> new ResourceNotFoundException("Dictionary not found with name: " + dictionaryImport.getTarget()));
        var file = importFileResolver.resolve(dictionaryImport.getSource());
        var transaction = new TransactionTemplate(transactionManager);
        var imported = new AtomicLong();
        var skipped = new AtomicLong();

        // Each chunk is committed in its own transaction. Re-running the import is safe:
        // headwords and entries that already exist are skipped.
        JsonLinesChunkReader.readInChunks(file, objectMapper, DictionaryEntryDto.class, CHUNK_SIZE, chunk -> {
            Long importedInChunk = transaction.execute(status -> {
                long count = 0;
                for (var entryDto : chunk) {
                    if (importEntry(dictionary, entryDto)) {
                        count++;
                    }
                }
                return count;
            });
            imported.addAndGet(importedInChunk);
            skipped.addAndGet(chunk.size() - importedInChunk);
        });

        log.info("DictionaryImport {} finished: imported {}, skipped {} existing", file, imported.get(), skipped.get());
        return dictionaryImportDto;
    }

    /**
     * @return true if the entry was inserted, false if it already existed
     */
    private boolean importEntry(Dictionary dictionary, DictionaryEntryDto entryDto) {
        var entry = dictionaryEntryMapper.toEntity(entryDto);
        entry.setId(null);

        // Lexemes must be imported beforehand by the LexiconImport.
        var lexeme = findLexeme(entry.getLexeme());
        var headword = findOrCreateHeadword(dictionary, entry.getHeadword());

        // The import lists entries, not headwords, so several entries may share one headword.
        if (dictionaryEntryRepository.existsByHeadwordAndLexeme(headword, lexeme)) {
            return false;
        }

        entry.setHeadword(headword);
        entry.setLexeme(lexeme);
        if (entry.getSenses() != null) {
            entry.getSenses().forEach(sense -> {
                sense.setId(null);
                sense.setEntry(entry);
            });
        }
        dictionaryEntryRepository.save(entry);
        return true;
    }

    private DictionaryHeadword findOrCreateHeadword(Dictionary dictionary, DictionaryHeadword headwordRef) {
        return dictionaryHeadwordRepository
                .findByDictionaryAndTitle(dictionary, headwordRef.getTitle())
                .orElseGet(() -> {
                    headwordRef.setId(null);
                    headwordRef.setDictionary(dictionary);
                    // Entries are saved individually, so no entries cascade from the headword.
                    headwordRef.setEntries(new ArrayList<>());
                    return dictionaryHeadwordRepository.save(headwordRef);
                });
    }

    private Lexeme findLexeme(Lexeme lexemeRef) {
        var lexicon = lexemeRef.getLexicon();
        var partOfSpeechName = lexemeRef.getPartOfSpeech().getName();
        var notation = lexemeRef.getWord().getNotation();
        return lexemeRepository
                .findByLexiconLanguageAndWordNotationAndPartOfSpeechName(lexicon.getLanguage(), notation, partOfSpeechName)
                .orElseThrow(() -> new ResourceNotFoundException("Lexeme not found for '" + notation.getValue()
                        + "' (" + partOfSpeechName + "). Import the lexicon first."));
    }
}
