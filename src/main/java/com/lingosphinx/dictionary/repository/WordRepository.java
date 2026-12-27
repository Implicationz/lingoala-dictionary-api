package com.lingosphinx.dictionary.repository;

import com.lingosphinx.dictionary.domain.LanguageCode;
import com.lingosphinx.dictionary.domain.Notation;
import com.lingosphinx.dictionary.domain.Word;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface WordRepository extends JpaRepository<Word, Long> {
    Optional<Word> findByNotation(Notation notation);

    List<Word> findByNotationInAndLanguage(Collection<Notation> notations, LanguageCode language);
}
