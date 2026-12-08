package com.lingosphinx.dictionary.service;

import com.lingosphinx.dictionary.domain.Notation;
import com.lingosphinx.dictionary.domain.Word;
import com.lingosphinx.dictionary.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WordResolver {

    private final WordRepository wordRepository;

    public Word resolve(Notation notation) {
        return wordRepository.findByNotation(notation)
                .orElseGet(() -> wordRepository.save(Word.builder().notation(notation).build()));
    }
}
