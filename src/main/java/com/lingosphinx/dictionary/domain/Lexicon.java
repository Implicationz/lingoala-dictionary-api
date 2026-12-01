package com.lingosphinx.dictionary.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;

@Entity
@BatchSize(size = 30)
@Table(
        uniqueConstraints = @UniqueConstraint(columnNames = {"language"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lexicon extends BaseEntity {

    private LanguageCode language;

}
