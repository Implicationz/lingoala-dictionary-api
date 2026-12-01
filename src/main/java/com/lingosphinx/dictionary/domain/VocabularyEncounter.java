package com.lingosphinx.dictionary.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"entry_id", "source_id"})
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VocabularyEncounter extends BaseEntity {

    @ManyToOne(optional = false)
    private VocabularyEntry entry;
    @ManyToOne(optional = false)
    private VocabularySource source;
    @ManyToOne(optional = false)
    private WordForm wordForm;
    private String text;
}