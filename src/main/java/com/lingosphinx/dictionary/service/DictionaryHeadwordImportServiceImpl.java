package com.lingosphinx.dictionary.service;

import com.lingosphinx.dictionary.domain.*;
import com.lingosphinx.dictionary.dto.DictionaryHeadwordImportDto;
import com.lingosphinx.dictionary.exception.ResourceNotFoundException;
import com.lingosphinx.dictionary.mapper.DictionaryHeadwordImportMapper;
import com.lingosphinx.dictionary.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class DictionaryHeadwordImportServiceImpl implements DictionaryHeadwordImportService {

    private final DictionaryRepository dictionaryRepository;
    private final DictionaryHeadwordRepository dictionaryHeadwordRepository;
    private final DictionaryEntryRepository dictionaryEntryRepository;
    private final LexemeRepository lexemeRepository;
    private final LexiconRepository lexiconRepository;
    private final PartOfSpeechRepository partOfSpeechRepository;
    private final WordFormRepository wordFormRepository;
    private final FormRepository formRepository;
    private final DictionaryHeadwordImportMapper dictionaryHeadwordImportMapper;
    private final WordResolver wordResolver;
    private final PronunciationResolver pronunciationResolver;

    @Override
    public DictionaryHeadwordImportDto create(DictionaryHeadwordImportDto dictionaryHeadwordImportDto) {
        var dictionaryHeadwordImport = dictionaryHeadwordImportMapper.toEntity(dictionaryHeadwordImportDto);
        var savedDictionaryHeadword = processHeadword(dictionaryHeadwordImport.getHeadword());
        log.info("DictionaryHeadwordImport created with id: {}", savedDictionaryHeadword.getId());
        dictionaryHeadwordImport.setHeadword(savedDictionaryHeadword);
        return dictionaryHeadwordImportMapper.toDto(dictionaryHeadwordImport);
    }

    private DictionaryHeadword processHeadword(DictionaryHeadword headword) {

        var dictionary = headword.getDictionary();
        var foundDictionary = dictionaryRepository.findByName(dictionary.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Dictionary not found with name: " + dictionary.getName()));

        var existing = dictionaryHeadwordRepository
                .findByDictionaryAndTitle(foundDictionary, headword.getTitle())
                .orElse(null);

        if (existing != null) {
            return existing;
        }

        headword.setDictionary(foundDictionary);
        headword.setEntries(
                headword.getEntries().stream()
                        .map(entry -> this.processEntry(headword, entry))
                        .toList()
        );
        return dictionaryHeadwordRepository.save(headword);
    }

    private DictionaryEntry processEntry(DictionaryHeadword headword, DictionaryEntry entry) {
        var lexeme = processLexeme(entry.getLexeme());
        entry.setHeadword(headword);
        entry.setLexeme(lexeme);
        entry.getSenses().forEach(sense -> {
            sense.setEntry(entry);
        });
        return entry;
    }

    private Lexeme processLexeme(Lexeme lexeme) {
        var lexicon = processLexicon(lexeme.getLexicon());
        var partOfSpeech = processPartOfSpeech(lexeme.getPartOfSpeech());
        var word = wordResolver.resolve(lexeme.getWord().getNotation());

        var existing = lexemeRepository
                .findByLexiconAndWordAndPartOfSpeech(lexicon, word, partOfSpeech)
                .orElse(null);

        if (existing != null) {
            return existing;
        }

        lexeme.setLexicon(lexicon);
        lexeme.setPartOfSpeech(partOfSpeech);
        lexeme.setWord(word);
        lexeme.setWordForms(
                lexeme.getWordForms().stream()
                        .map((wordForm) -> processWordForm(lexeme, wordForm))
                        .toList()
        );
        return lexemeRepository.save(lexeme);
    }

    private Lexicon processLexicon(Lexicon lexicon) {
        return lexiconRepository
                .findByLanguage(lexicon.getLanguage())
                .orElseGet(() -> lexiconRepository.save(lexicon));
    }

    private PartOfSpeech processPartOfSpeech(PartOfSpeech pos) {
        return partOfSpeechRepository
                .findByName(pos.getName())
                .orElseGet(() -> partOfSpeechRepository.save(pos));
    }

    private WordForm processWordForm(Lexeme lexeme, WordForm wordForm) {
        var form = processForm(wordForm.getForm());
        wordForm.setLexeme(lexeme);
        wordForm.setWord(wordResolver.resolve(wordForm.getWord().getNotation()));
        wordForm.setForm(form);
        if (wordForm.getPronunciation() != null) {
            wordForm.setPronunciation(pronunciationResolver.resolve(wordForm.getPronunciation().getText()));
        }
        return wordForm;
    }

    private Form processForm(Form form) {
        return formRepository
                .findByName(form.getName())
                .orElseGet(() -> formRepository.save(form));
    }
}
