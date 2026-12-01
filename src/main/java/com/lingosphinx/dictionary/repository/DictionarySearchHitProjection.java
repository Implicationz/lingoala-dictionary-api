package com.lingosphinx.dictionary.repository;

import com.lingosphinx.dictionary.domain.Notation;

public interface DictionarySearchHitProjection {
    Long getHeadwordId();
    Long getEntryId();
    Notation getLexemeNotation();
    String getLexemePartOfSpeechName();
    Notation getWordFormNotation();
    String getWordFormFormName();
}
