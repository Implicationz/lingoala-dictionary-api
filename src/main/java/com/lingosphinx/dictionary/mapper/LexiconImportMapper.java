package com.lingosphinx.dictionary.mapper;

import com.lingosphinx.dictionary.domain.LexiconImport;
import com.lingosphinx.dictionary.dto.LexiconImportDto;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface LexiconImportMapper {
    LexiconImportDto toDto(LexiconImport lexiconImport);
    LexiconImport toEntity(LexiconImportDto lexiconImportDto);
}
