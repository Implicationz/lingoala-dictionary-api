package com.lingosphinx.dictionary.repository;

import com.lingosphinx.dictionary.domain.Notation;
import com.lingosphinx.dictionary.domain.ProficiencyLevel;

public interface VocabularySearchHitProjection {
    Long getEntryId();
    ProficiencyLevel getEntryProficiency();
    Notation getLexemeNotation();
    String getLexemePartOfSpeechName();
    Notation getWordFormNotation();
    String getWordFormFormName();
}
