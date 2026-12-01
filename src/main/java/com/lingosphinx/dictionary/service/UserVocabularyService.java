package com.lingosphinx.dictionary.service;

import com.lingosphinx.dictionary.dto.VocabularyDto;

public interface UserVocabularyService {

    CreateResult create(VocabularyDto vocabulary);

    record CreateResult(VocabularyDto vocabulary, boolean created) {
    }
}
