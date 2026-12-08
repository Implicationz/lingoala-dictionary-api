package com.lingosphinx.dictionary.repository;
import com.lingosphinx.dictionary.domain.Lexeme;
import org.springframework.data.jpa.domain.Specification;

public class LexemeSpecifications {
    public static Specification<Lexeme> wordNotationFuzzy(String notation) {
        return (root, query, cb) -> cb.like(cb.lower(root.get("word").get("notation").as(String.class)), notation.toLowerCase() + "%");
    }
}
