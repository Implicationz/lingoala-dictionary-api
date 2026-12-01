package com.lingosphinx.dictionary.mapper;

import com.lingosphinx.dictionary.domain.*;
import com.lingosphinx.dictionary.dto.*;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface VocabularyMapper {
    VocabularyDto toDto(Vocabulary vocabulary);
    Vocabulary toEntity(VocabularyDto vocabularyDto);

    @Mapping(target = "headwords", ignore = true)
    DictionaryDto toDto(Dictionary dictionary);
    @Mapping(target = "headwords", ignore = true)
    Dictionary toEntity(DictionaryDto dictionaryDto);

    @Mapping(target = "vocabularies", ignore = true)
    VocabularyLearnerDto toDto(VocabularyLearner vocabularyLearner);
    @Mapping(target = "vocabularies", ignore = true)
    VocabularyLearner toEntity(VocabularyLearnerDto vocabularyLearnerDto);

    @Mapping(target = "vocabulary", ignore = true)
    VocabularyEntryDto toDto(VocabularyEntry vocabularyEntry);
    @Mapping(target = "vocabulary", ignore = true)
    VocabularyEntry toEntity(VocabularyEntryDto VocabularyEntryDto);

    @Mapping(target = "headword", ignore = true)
    @Mapping(target = "lexeme", ignore = true)
    @Mapping(target = "senses", ignore = true)
    DictionaryEntryDto toDto(DictionaryEntry dictionaryEntry);
    @Mapping(target = "headword", ignore = true)
    @Mapping(target = "lexeme", ignore = true)
    @Mapping(target = "senses", ignore = true)
    DictionaryEntry toEntity(DictionaryEntryDto dictionaryEntryDto);

    @Mapping(target = "entries", ignore = true)
    @Mapping(target = "dictionary", ignore = true)
    void updateEntityFromDto(VocabularyDto vocabularyDto, @MappingTarget Vocabulary vocabulary);

    @Mapping(target = "vocabulary", ignore = true)
    @Mapping(target = "dictionaryEntry", ignore = true)
    void updateEntityFromDto(VocabularyEntryDto vocabularyEntryDto, @MappingTarget VocabularyEntry vocabularyEntry);
}
