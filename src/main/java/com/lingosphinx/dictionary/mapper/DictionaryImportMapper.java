package com.lingosphinx.dictionary.mapper;

import com.lingosphinx.dictionary.domain.DictionaryImport;
import com.lingosphinx.dictionary.dto.DictionaryImportDto;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface DictionaryImportMapper {
    DictionaryImportDto toDto(DictionaryImport dictionaryImport);
    DictionaryImport toEntity(DictionaryImportDto dictionaryImportDto);
}
