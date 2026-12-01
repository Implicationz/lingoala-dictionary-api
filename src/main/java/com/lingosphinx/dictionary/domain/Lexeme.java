package com.lingosphinx.dictionary.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;

import java.util.List;

@Entity
@BatchSize(size = 30)
@Table(
        indexes = @Index(name = "idx_lexeme_lexicon_notation_pos", columnList = "lexicon_id, notation, part_of_speech_id")
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lexeme extends BaseEntity {

    @ManyToOne(optional = false)
    private Lexicon lexicon;

    private Notation notation;

    @ManyToOne(optional = false)
    private PartOfSpeech partOfSpeech;

    @BatchSize(size = 30)
    @OneToMany(mappedBy = "lexeme", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WordForm> wordForms;
}