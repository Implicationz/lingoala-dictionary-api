package com.lingosphinx.dictionary.service;

import com.lingosphinx.dictionary.domain.Form;
import com.lingosphinx.dictionary.domain.Lexeme;
import com.lingosphinx.dictionary.domain.LanguageCode;
import com.lingosphinx.dictionary.domain.Lexicon;
import com.lingosphinx.dictionary.domain.Notation;
import com.lingosphinx.dictionary.domain.PartOfSpeech;
import com.lingosphinx.dictionary.domain.Pronunciation;
import com.lingosphinx.dictionary.domain.Word;
import com.lingosphinx.dictionary.domain.WordForm;
import com.lingosphinx.dictionary.dto.LexemeDto;
import com.lingosphinx.dictionary.mapper.LexemeMapper;
import com.lingosphinx.dictionary.repository.FormRepository;
import com.lingosphinx.dictionary.repository.LexemeRepository;
import com.lingosphinx.dictionary.repository.PartOfSpeechRepository;
import com.lingosphinx.dictionary.repository.PronunciationRepository;
import com.lingosphinx.dictionary.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class LexiconImporter {

    private final LexemeMapper lexemeMapper;
    private final LexemeRepository lexemeRepository;
    private final PartOfSpeechRepository partOfSpeechRepository;
    private final FormRepository formRepository;
    private final WordRepository wordRepository;
    private final PronunciationRepository pronunciationRepository;

    /**
     * Imports one chunk in its own transaction. Referenced parts of speech, forms and words are resolved
     * in bulk, so each chunk costs a fixed number of queries instead of several per lexeme.
     *
     * @return the number of lexemes inserted; the others already existed or are duplicates within the chunk
     */
    @Transactional
    public long importChunk(Lexicon lexicon, List<LexemeDto> chunk) {
        var lexemes = chunk.stream().map(this::toNewEntity).toList();
        var wordForms = lexemes.stream()
                .filter(lexeme -> lexeme.getWordForms() != null)
                .flatMap(lexeme -> lexeme.getWordForms().stream())
                .toList();

        var partsOfSpeech = resolvePartsOfSpeech(lexemes);
        var forms = resolveForms(wordForms.stream().map(wordForm -> wordForm.getForm().getName()).collect(Collectors.toSet()));
        var pronunciations = resolvePronunciations(wordForms.stream()
                .map(WordForm::getPronunciation)
                .filter(Objects::nonNull)
                .map(Pronunciation::getText)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet()));
        var incomingWords = new HashMap<Notation, Word>();
        lexemes.forEach(lexeme -> incomingWords.putIfAbsent(lexeme.getWord().getNotation(), lexeme.getWord()));
        wordForms.forEach(wordForm -> incomingWords.putIfAbsent(wordForm.getWord().getNotation(), wordForm.getWord()));
        var words = resolveWords(incomingWords, lexicon.getLanguage());

        var lexemeWords = lexemes.stream().map(lexeme -> words.get(lexeme.getWord().getNotation())).distinct().toList();
        var seen = new HashSet<LexemeKey>();
        for (var existing : lexemeRepository.findByLexiconAndWordIn(lexicon, lexemeWords)) {
            seen.add(new LexemeKey(existing.getWord().getId(), existing.getPartOfSpeech().getId()));
        }

        var toInsert = new ArrayList<Lexeme>(lexemes.size());
        for (var lexeme : lexemes) {
            var word = words.get(lexeme.getWord().getNotation());
            var partOfSpeech = partsOfSpeech.get(lexeme.getPartOfSpeech().getName());
            if (!seen.add(new LexemeKey(word.getId(), partOfSpeech.getId()))) {
                continue;
            }
            lexeme.setLexicon(lexicon);
            lexeme.setWord(word);
            lexeme.setPartOfSpeech(partOfSpeech);
            if (lexeme.getWordForms() != null) {
                lexeme.setWordForms(
                        lexeme.getWordForms().stream()
                                .map(wordForm -> resolveWordForm(lexeme, wordForm, words, forms, pronunciations))
                                .toList()
                );
            }
            toInsert.add(lexeme);
        }

        lexemeRepository.saveAll(toInsert);
        return toInsert.size();
    }

    private Lexeme toNewEntity(LexemeDto lexemeDto) {
        var lexeme = lexemeMapper.toEntity(lexemeDto);
        lexeme.setId(null);
        return lexeme;
    }

    private Map<String, PartOfSpeech> resolvePartsOfSpeech(List<Lexeme> lexemes) {
        var names = lexemes.stream().map(lexeme -> lexeme.getPartOfSpeech().getName()).collect(Collectors.toSet());
        var resolved = new HashMap<String, PartOfSpeech>();
        partOfSpeechRepository.findByNameIn(names).forEach(partOfSpeech -> resolved.put(partOfSpeech.getName(), partOfSpeech));
        var missing = names.stream()
                .filter(name -> !resolved.containsKey(name))
                .map(name -> PartOfSpeech.builder().name(name).build())
                .toList();
        partOfSpeechRepository.saveAll(missing).forEach(partOfSpeech -> resolved.put(partOfSpeech.getName(), partOfSpeech));
        return resolved;
    }

    private Map<String, Form> resolveForms(Collection<String> names) {
        var resolved = new HashMap<String, Form>();
        formRepository.findByNameIn(names).forEach(form -> resolved.put(form.getName(), form));
        var missing = names.stream()
                .filter(name -> !resolved.containsKey(name))
                .map(name -> Form.builder().name(name).build())
                .toList();
        formRepository.saveAll(missing).forEach(form -> resolved.put(form.getName(), form));
        return resolved;
    }

    private Map<String, Pronunciation> resolvePronunciations(Collection<String> texts) {
        var resolved = new HashMap<String, Pronunciation>();
        pronunciationRepository.findByTextIn(texts).forEach(pronunciation -> resolved.put(pronunciation.getText(), pronunciation));
        var missing = texts.stream()
                .filter(text -> !resolved.containsKey(text))
                .map(text -> Pronunciation.builder().text(text).build())
                .toList();
        pronunciationRepository.saveAll(missing).forEach(pronunciation -> resolved.put(pronunciation.getText(), pronunciation));
        return resolved;
    }

    private Map<Notation, Word> resolveWords(Map<Notation, Word> incoming, LanguageCode language) {
        var resolved = new HashMap<Notation, Word>();
        wordRepository.findByNotationInAndLanguage(incoming.keySet(), language).forEach(word -> {
            var frequency = incoming.get(word.getNotation()).getFrequency();
            if (frequency != null) {
                word.setFrequency(frequency);
            }
            resolved.put(word.getNotation(), word);
        });
        var missing = incoming.entrySet().stream()
                .filter(entry -> !resolved.containsKey(entry.getKey()))
                .map(entry -> Word.builder().notation(entry.getKey()).language(language)
                        .frequency(entry.getValue().getFrequency()).build())
                .toList();
        wordRepository.saveAll(missing).forEach(word -> resolved.put(word.getNotation(), word));
        return resolved;
    }

    private WordForm resolveWordForm(Lexeme lexeme, WordForm wordForm, Map<Notation, Word> words, Map<String, Form> forms,
                                     Map<String, Pronunciation> pronunciations) {
        wordForm.setId(null);
        wordForm.setLexeme(lexeme);
        wordForm.setWord(words.get(wordForm.getWord().getNotation()));
        wordForm.setForm(forms.get(wordForm.getForm().getName()));
        if (wordForm.getPronunciation() != null) {
            wordForm.setPronunciation(pronunciations.get(wordForm.getPronunciation().getText()));
        }
        return wordForm;
    }

    private record LexemeKey(Long wordId, Long partOfSpeechId) {
    }
}
