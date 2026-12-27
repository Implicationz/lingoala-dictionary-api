package com.lingosphinx.dictionary.domain;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonSerialize(using = WordFrequencySerializer.class)
@JsonDeserialize(using = WordFrequencyDeserializer.class)
public class WordFrequency {
    Integer value;

    public static WordFrequency valueOf(Integer value) {
        return new WordFrequency(value);
    }
}
