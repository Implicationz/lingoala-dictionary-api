package com.lingosphinx.dictionary.dto;

import com.lingosphinx.dictionary.domain.Notation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WordFormDto {

    private Long id;
    private LexemeDto lexeme;
    private Notation notation;
    private FormDto form;

}