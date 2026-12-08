package com.lingosphinx.dictionary.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lingosphinx.dictionary.domain.Form;
import com.lingosphinx.dictionary.domain.LanguageCode;
import com.lingosphinx.dictionary.domain.Lexeme;
import com.lingosphinx.dictionary.domain.Lexicon;
import com.lingosphinx.dictionary.domain.PartOfSpeech;
import com.lingosphinx.dictionary.domain.WordForm;
import com.lingosphinx.dictionary.dto.LexemeDto;
import com.lingosphinx.dictionary.dto.LexiconImportDto;
import com.lingosphinx.dictionary.exception.ResourceNotFoundException;
import com.lingosphinx.dictionary.mapper.LexemeMapper;
import com.lingosphinx.dictionary.mapper.LexiconImportMapper;
import com.lingosphinx.dictionary.repository.FormRepository;
import com.lingosphinx.dictionary.repository.LexemeRepository;
import com.lingosphinx.dictionary.repository.LexiconRepository;
import com.lingosphinx.dictionary.repository.PartOfSpeechRepository;
import com.lingosphinx.dictionary.utility.ImportFileResolver;
import com.lingosphinx.dictionary.utility.JsonLinesChunkReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.concurrent.atomic.AtomicLong;

@Service
@RequiredArgsConstructor
@Slf4j
public class LexiconImportServiceImpl implements LexiconImportService {

    private static final int CHUNK_SIZE = 500;

    private final ImportFileResolver importFileResolver;
    private final ObjectMapper objectMapper;
    private final PlatformTransactionManager transactionManager;
    private final LexiconImportMapper lexiconImportMapper;
    private final LexemeMapper lexemeMapper;
    private final LexemeRepository lexemeRepository;
    private final LexiconRepository lexiconRepository;
    private final PartOfSpeechRepository partOfSpeechRepository;
    private final FormRepository formRepository;
    private final WordResolver wordResolver;

    @Override
    public LexiconImportDto create(LexiconImportDto lexiconImportDto) {
        var lexiconImport = lexiconImportMapper.toEntity(lexiconImportDto);
        var language = LanguageCode.valueOf(lexiconImport.getTarget());
        var lexicon = lexiconRepository.findByLanguage(language)
                .orElseThrow(() -> new ResourceNotFoundException("Lexicon not found with language: " + language));
        var file = importFileResolver.resolve(lexiconImport.getSource());
        var transaction = new TransactionTemplate(transactionManager);
        var imported = new AtomicLong();
        var skipped = new AtomicLong();

        // Each chunk is committed in its own transaction so a multi-GB file never runs in one transaction.
        JsonLinesChunkReader.readInChunks(file, objectMapper, LexemeDto.class, CHUNK_SIZE, chunk -> {
            Long importedInChunk = transaction.execute(status -> {
                long count = 0;
                for (var lexemeDto : chunk) {
                    if (importLexeme(lexicon, lexemeDto)) {
                        count++;
                    }
                }
                return count;
            });
            imported.addAndGet(importedInChunk);
            skipped.addAndGet(chunk.size() - importedInChunk);
        });

        log.info("LexiconImport {} finished: imported {}, skipped {} existing", file, imported.get(), skipped.get());
        return lexiconImportDto;
    }

    /**
     * @return true if the lexeme was inserted, false if it already existed
     */
    private boolean importLexeme(Lexicon lexicon, LexemeDto lexemeDto) {
        var lexeme = lexemeMapper.toEntity(lexemeDto);
        lexeme.setId(null);

        var partOfSpeech = processPartOfSpeech(lexeme.getPartOfSpeech());
        var word = wordResolver.resolve(lexeme.getWord().getNotation());

        if (lexemeRepository.findByLexiconAndWordAndPartOfSpeech(lexicon, word, partOfSpeech).isPresent()) {
            return false;
        }

        lexeme.setLexicon(lexicon);
        lexeme.setPartOfSpeech(partOfSpeech);
        lexeme.setWord(word);
        if (lexeme.getWordForms() != null) {
            lexeme.setWordForms(
                    lexeme.getWordForms().stream()
                            .map(wordForm -> processWordForm(lexeme, wordForm))
                            .toList()
            );
        }
        lexemeRepository.save(lexeme);
        return true;
    }

    private PartOfSpeech processPartOfSpeech(PartOfSpeech partOfSpeech) {
        return partOfSpeechRepository
                .findByName(partOfSpeech.getName())
                .orElseGet(() -> {
                    partOfSpeech.setId(null);
                    return partOfSpeechRepository.save(partOfSpeech);
                });
    }

    private WordForm processWordForm(Lexeme lexeme, WordForm wordForm) {
        wordForm.setId(null);
        wordForm.setLexeme(lexeme);
        wordForm.setWord(wordResolver.resolve(wordForm.getWord().getNotation()));
        wordForm.setForm(processForm(wordForm.getForm()));
        return wordForm;
    }

    private Form processForm(Form form) {
        return formRepository
                .findByName(form.getName())
                .orElseGet(() -> {
                    form.setId(null);
                    return formRepository.save(form);
                });
    }
}
