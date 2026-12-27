package com.lingosphinx.dictionary.service;

import com.lingosphinx.dictionary.domain.Form;
import com.lingosphinx.dictionary.domain.Lexeme;
import com.lingosphinx.dictionary.domain.LanguageCode;
import com.lingosphinx.dictionary.domain.Lexicon;
import com.lingosphinx.dictionary.domain.Notation;
import com.lingosphinx.dictionary.domain.PartOfSpeech;
import com.lingosphinx.dictionary.domain.Word;
import com.lingosphinx.dictionary.domain.WordForm;
import com.lingosphinx.dictionary.dto.LexemeDto;
import com.lingosphinx.dictionary.mapper.LexemeMapper;
import com.lingosphinx.dictionary.repository.FormRepository;
import com.lingosphinx.dictionary.repository.LexemeRepository;
import com.lingosphinx.dictionary.repository.PartOfSpeechRepository;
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
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
public class LexiconImporter {

    private final LexemeMapper lexemeMapper;
    private final LexemeRepository lexemeRepository;
    private final PartOfSpeechRepository partOfSpeechRepository;
    private final FormRepository formRepository;
    private final WordRepository wordRepository;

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
        var words = resolveWords(Stream.concat(
                lexemes.stream().map(lexeme -> lexeme.getWord().getNotation()),
                wordForms.stream().map(wordForm -> wordForm.getWord().getNotation())
        ).collect(Collectors.toSet()), lexicon.getLanguage());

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
                                .map(wordForm -> resolveWordForm(lexeme, wordForm, words, forms))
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

    private Map<Notation, Word> resolveWords(Set<Notation> notations, LanguageCode language) {
        var resolved = new HashMap<Notation, Word>();
        wordRepository.findByNotationInAndLanguage(notations, language).forEach(word -> resolved.put(word.getNotation(), word));
        var missing = notations.stream()
                .filter(notation -> !resolved.containsKey(notation))
                .map(notation -> Word.builder().notation(notation).language(language).build())
                .toList();
        wordRepository.saveAll(missing).forEach(word -> resolved.put(word.getNotation(), word));
        return resolved;
    }

    private WordForm resolveWordForm(Lexeme lexeme, WordForm wordForm, Map<Notation, Word> words, Map<String, Form> forms) {
        wordForm.setId(null);
        wordForm.setLexeme(lexeme);
        wordForm.setWord(words.get(wordForm.getWord().getNotation()));
        wordForm.setForm(forms.get(wordForm.getForm().getName()));
        return wordForm;
    }

    private record LexemeKey(Long wordId, Long partOfSpeechId) {
    }
}
