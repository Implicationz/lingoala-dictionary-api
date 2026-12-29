package com.lingosphinx.dictionary.service;

import com.lingosphinx.dictionary.domain.Lexeme;
import com.lingosphinx.dictionary.domain.WordForm;
import com.lingosphinx.dictionary.dto.LexemeDto;
import com.lingosphinx.dictionary.dto.WordFormDto;
import com.lingosphinx.dictionary.exception.ResourceNotFoundException;
import com.lingosphinx.dictionary.mapper.LexemeMapper;
import com.lingosphinx.dictionary.repository.LexemeRepository;
import com.lingosphinx.dictionary.repository.LexemeSpecifications;
import com.lingosphinx.dictionary.utility.EntitySyncUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class LexemeServiceImpl implements LexemeService {

    private final LexemeRepository lexemeRepository;
    private final LexemeMapper lexemeMapper;
    private final WordResolver wordResolver;
    private final PronunciationResolver pronunciationResolver;

    @Override
    public LexemeDto create(LexemeDto lexemeDto) {
        var lexeme = lexemeMapper.toEntity(lexemeDto);
        if (lexemeDto.getWord() != null) {
            lexeme.setWord(wordResolver.resolve(lexemeDto.getWord().getNotation()));
        }
        if (lexeme.getWordForms() != null) {
            lexeme.getWordForms().forEach(this::resolveWordFormReferences);
        }
        var savedLexeme = lexemeRepository.save(lexeme);
        log.info("Lexeme created with id: {}", savedLexeme.getId());
        return lexemeMapper.toDto(savedLexeme);
    }

    @Override
    @Transactional(readOnly = true)
    public LexemeDto readById(Long id) {
        var lexeme = lexemeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lexeme not found"));
        log.info("Lexeme found with id: {}", id);
        return lexemeMapper.toDto(lexeme);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LexemeDto> readAll(String word) {
        List<Lexeme> lexemes;
        if (word != null && !word.isBlank()) {
            lexemes = lexemeRepository.findAll(LexemeSpecifications.wordNotationFuzzy(word));
        } else {
            lexemes = lexemeRepository.findAll();
        }
        log.info("Reading all lexemes with word filter: {}", word);
        return lexemeMapper.toDtoList(lexemes);
    }


    @Override
    public LexemeDto update(Long id, LexemeDto lexemeDto) {
        var existingLexeme = lexemeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lexeme not found"));
        lexemeMapper.updateEntityFromDto(lexemeDto, existingLexeme);
        if (lexemeDto.getWord() != null) {
            existingLexeme.setWord(wordResolver.resolve(lexemeDto.getWord().getNotation()));
        }
        EntitySyncUtils.syncChildEntities(existingLexeme.getWordForms(), lexemeDto.getWordForms(),
                WordForm::getId,
                WordFormDto::getId,
                wordFormDto -> {
                    var wordForm = lexemeMapper.toEntity(wordFormDto);
                    resolveWordFormReferences(wordForm);
                    return wordForm;
                },
                wordForm -> wordForm.setLexeme(existingLexeme),
                (wordFormDto, wordForm) -> {
                    lexemeMapper.updateEntityFromDto(wordFormDto, wordForm);
                    if (wordFormDto.getWord() != null) {
                        wordForm.setWord(wordResolver.resolve(wordFormDto.getWord().getNotation()));
                    }
                    if (wordFormDto.getPronunciation() != null) {
                        wordForm.setPronunciation(pronunciationResolver.resolve(wordFormDto.getPronunciation().getText()));
                    }
                }
                );
        lexemeRepository.flush();
        log.info("Lexeme updated with id: {}", id);
        return lexemeMapper.toDto(existingLexeme);
    }

    @Override
    public void delete(Long id) {
        lexemeRepository.deleteById(id);
        log.info("Lexeme deleted with id: {}", id);
    }

    private void resolveWordFormReferences(WordForm wordForm) {
        if (wordForm.getWord() != null) {
            wordForm.setWord(wordResolver.resolve(wordForm.getWord().getNotation()));
        }
        if (wordForm.getPronunciation() != null) {
            wordForm.setPronunciation(pronunciationResolver.resolve(wordForm.getPronunciation().getText()));
        }
    }
}