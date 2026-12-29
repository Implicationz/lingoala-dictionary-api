package com.lingosphinx.dictionary.service;

import com.lingosphinx.dictionary.domain.Pronunciation;
import com.lingosphinx.dictionary.repository.PronunciationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PronunciationResolver {

    private final PronunciationRepository pronunciationRepository;

    public Pronunciation resolve(String text) {
        return pronunciationRepository.findByText(text)
                .orElseGet(() -> pronunciationRepository.save(Pronunciation.builder().text(text).build()));
    }
}
