package com.lingosphinx.dictionary.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;

@Entity
@BatchSize(size = 30)
@Table(
        indexes = @Index(name = "idx_word_form_word", columnList = "word_id, lexeme_id, form_id"),
        uniqueConstraints = @UniqueConstraint(columnNames = {"lexeme_id", "form_id", "word_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WordForm extends BaseEntity {

    @ManyToOne(optional = false)
    private Lexeme lexeme;
    @ManyToOne(optional = false)
    private Word word;
    @ManyToOne(optional = false)
    private Form form;
    @ManyToOne
    private Pronunciation pronunciation;

}