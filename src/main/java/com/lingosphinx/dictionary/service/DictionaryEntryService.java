package com.lingosphinx.dictionary.service;

import com.lingosphinx.dictionary.dto.DictionaryEntryDto;

import java.util.List;

public interface DictionaryEntryService {
    DictionaryEntryDto create(DictionaryEntryDto dictionaryEntry);
    DictionaryEntryDto readById(Long id);
    List<DictionaryEntryDto> readAll();
    DictionaryEntryDto update(Long id, DictionaryEntryDto dictionaryEntry);
    void delete(Long id);
}
