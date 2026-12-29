package com.lingosphinx.dictionary.repository;

import com.lingosphinx.dictionary.domain.Lexeme;
import com.lingosphinx.dictionary.domain.Lexicon;
import com.lingosphinx.dictionary.domain.Notation;
import com.lingosphinx.dictionary.domain.PartOfSpeech;
import com.lingosphinx.dictionary.domain.Word;
import com.lingosphinx.dictionary.domain.WordForm;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface LexemeRepository extends JpaRepository<Lexeme, Long>, JpaSpecificationExecutor<Lexeme> {
    Optional<Lexeme> findByLexiconAndWordAndPartOfSpeech(Lexicon lexicon, Word word, PartOfSpeech partOfSpeech);

    List<Lexeme> findByLexiconAndWordIn(Lexicon lexicon, Collection<Word> words);

    @QueryHints(@QueryHint(name = "org.hibernate.readOnly", value = "true"))
    List<Lexeme> findByLexiconAndWordNotationIn(Lexicon lexicon, Collection<Notation> notations);

    @EntityGraph(attributePaths = {"partOfSpeech", "lexicon"})
    @Override
    List<Lexeme> findAll(Specification<Lexeme> spec);

}
