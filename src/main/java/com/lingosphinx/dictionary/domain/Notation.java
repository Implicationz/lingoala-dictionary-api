package com.lingosphinx.dictionary.domain;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
@JsonSerialize(using = NotationSerializer.class)
@JsonDeserialize(using = NotationDeserializer.class)
public class Notation {
    String value;

    public static Notation valueOf(String value) {
        return new Notation(value);
    }
}
