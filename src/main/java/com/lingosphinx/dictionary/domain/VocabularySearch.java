package com.lingosphinx.dictionary.domain;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VocabularySearch {
    private Long dictionaryId;
    private String term;
    private List<VocabularySearchHit> hits;
}