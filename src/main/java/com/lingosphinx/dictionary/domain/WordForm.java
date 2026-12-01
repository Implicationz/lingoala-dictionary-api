package com.lingosphinx.dictionary.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        indexes = @Index(name = "idx_word_form_notation", columnList = "notation, lexeme_id, form_id"),
        uniqueConstraints = @UniqueConstraint(columnNames = {"lexeme_id", "form_id", "notation"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WordForm extends BaseEntity {

    @ManyToOne(optional = false)
    private Lexeme lexeme;
    private Notation notation;
    @ManyToOne(optional = false)
    private Form form;

}