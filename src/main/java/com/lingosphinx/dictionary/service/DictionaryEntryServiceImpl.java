package com.lingosphinx.dictionary.service;

import com.lingosphinx.dictionary.dto.DictionaryEntryDto;
import com.lingosphinx.dictionary.exception.ResourceNotFoundException;
import com.lingosphinx.dictionary.mapper.DictionaryEntryMapper;
import com.lingosphinx.dictionary.repository.DictionaryEntryRepository;
import com.lingosphinx.dictionary.repository.DictionaryHeadwordRepository;
import com.lingosphinx.dictionary.repository.LexemeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class DictionaryEntryServiceImpl implements DictionaryEntryService {

    private final DictionaryEntryRepository dictionaryEntryRepository;
    private final DictionaryHeadwordRepository dictionaryHeadwordRepository;
    private final LexemeRepository lexemeRepository;
    private final DictionaryEntryMapper dictionaryEntryMapper;

    @Override
    public DictionaryEntryDto create(DictionaryEntryDto dictionaryEntryDto) {
        var dictionaryEntry = dictionaryEntryMapper.toEntity(dictionaryEntryDto);
        dictionaryEntry.setHeadword(dictionaryHeadwordRepository.getReferenceById(dictionaryEntryDto.getHeadword().getId()));
        dictionaryEntry.setLexeme(lexemeRepository.getReferenceById(dictionaryEntryDto.getLexeme().getId()));
        var savedDictionaryEntry = dictionaryEntryRepository.save(dictionaryEntry);
        log.info("DictionaryEntry created with id: {}", savedDictionaryEntry.getId());
        return dictionaryEntryMapper.toDto(savedDictionaryEntry);
    }

    @Override
    @Transactional(readOnly = true)
    public DictionaryEntryDto readById(Long id) {
        var dictionaryEntry = dictionaryEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DictionaryEntry not found"));
        log.info("DictionaryEntry found with id: {}", id);
        return dictionaryEntryMapper.toDto(dictionaryEntry);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DictionaryEntryDto> readAll() {
        log.info("Reading all dictionaryEntries");
        return dictionaryEntryRepository.findAll().stream()
                .map(dictionaryEntryMapper::toDto)
                .toList();
    }

    @Override
    public DictionaryEntryDto update(Long id, DictionaryEntryDto dictionaryEntryDto) {
        var existingDictionaryEntry = dictionaryEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DictionaryEntry not found"));
        dictionaryEntryMapper.updateEntityFromDto(dictionaryEntryDto, existingDictionaryEntry);
        existingDictionaryEntry.setHeadword(dictionaryHeadwordRepository.getReferenceById(dictionaryEntryDto.getHeadword().getId()));
        existingDictionaryEntry.setLexeme(lexemeRepository.getReferenceById(dictionaryEntryDto.getLexeme().getId()));
        dictionaryEntryRepository.flush();
        log.info("DictionaryEntry updated with id: {}", id);
        return dictionaryEntryMapper.toDto(existingDictionaryEntry);
    }

    @Override
    public void delete(Long id) {
        dictionaryEntryRepository.deleteById(id);
        log.info("DictionaryEntry deleted with id: {}", id);
    }
}
