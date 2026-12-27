package com.lingosphinx.dictionary.mapper;

import com.lingosphinx.dictionary.domain.Dictionary;
import com.lingosphinx.dictionary.domain.DictionaryEntry;
import com.lingosphinx.dictionary.domain.DictionaryHeadword;
import com.lingosphinx.dictionary.domain.DictionarySense;
import com.lingosphinx.dictionary.domain.Lexeme;
import com.lingosphinx.dictionary.domain.WordForm;
import com.lingosphinx.dictionary.dto.DictionaryDto;
import com.lingosphinx.dictionary.dto.DictionaryEntryDto;
import com.lingosphinx.dictionary.dto.DictionaryHeadwordDto;
import com.lingosphinx.dictionary.dto.DictionarySenseDto;
import com.lingosphinx.dictionary.dto.LexemeDto;
import com.lingosphinx.dictionary.dto.WordFormDto;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface DictionaryEntryMapper {
    DictionaryEntryDto toDto(DictionaryEntry dictionaryEntry);
    DictionaryEntry toEntity(DictionaryEntryDto dictionaryEntryDto);

    @Mapping(target = "headword", ignore = true)
    @Mapping(target = "lexeme", ignore = true)
    @Mapping(target = "senses", ignore = true)
    void updateEntityFromDto(DictionaryEntryDto dictionaryEntryDto, @MappingTarget DictionaryEntry dictionaryEntry);

    @Mapping(target = "headwords", ignore = true)
    DictionaryDto toDto(Dictionary dictionary);
    @Mapping(target = "headwords", ignore = true)
    Dictionary toEntity(DictionaryDto dictionaryDto);

    @Mapping(target = "entries", ignore = true)
    DictionaryHeadwordDto toDto(DictionaryHeadword dictionaryHeadword);
    @Mapping(target = "entries", ignore = true)
    DictionaryHeadword toEntity(DictionaryHeadwordDto dictionaryHeadwordDto);

    @Mapping(target = "lexeme", ignore = true)
    WordFormDto toDto(WordForm wordForm);
    @Mapping(target = "lexeme", ignore = true)
    WordForm toEntity(WordFormDto wordFormDto);

    LexemeDto toDto(Lexeme lexeme);
    Lexeme toEntity(LexemeDto lexemeDto);

    @Mapping(target = "entry", ignore = true)
    DictionarySense toEntity(DictionarySenseDto dictionarySenseDto);
    @Mapping(target = "entry", ignore = true)
    DictionarySenseDto toDto(DictionarySense dictionarySense);
}
