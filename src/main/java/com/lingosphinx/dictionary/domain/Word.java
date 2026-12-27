package com.lingosphinx.dictionary.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;

@Entity
@BatchSize(size = 50)
@Table(
        uniqueConstraints = @UniqueConstraint(name = "uk_word_notation_language", columnNames = {"notation", "language"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Word extends BaseEntity {

    private Notation notation;
    private LanguageCode language;
    private WordFrequency frequency;
}
