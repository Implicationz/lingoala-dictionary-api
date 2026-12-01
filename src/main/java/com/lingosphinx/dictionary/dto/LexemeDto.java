package com.lingosphinx.dictionary.dto;

import com.lingosphinx.dictionary.domain.Notation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LexemeDto {

    private Long id;
    private Notation notation;
    private LexiconDto lexicon;
    private PartOfSpeechDto partOfSpeech;
    private List<WordFormDto> wordForms;
}