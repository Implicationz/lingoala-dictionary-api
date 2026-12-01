package com.lingosphinx.dictionary.repository;

import com.lingosphinx.dictionary.domain.LanguageCode;
import com.lingosphinx.dictionary.domain.Lexicon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LexiconRepository extends JpaRepository<Lexicon, Long> {
    Optional<Lexicon> findByLanguage(LanguageCode language);
}
