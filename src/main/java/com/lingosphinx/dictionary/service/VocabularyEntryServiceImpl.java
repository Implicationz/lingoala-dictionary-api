package com.lingosphinx.dictionary.service;

import com.lingosphinx.dictionary.domain.VocabularyEncounter;
import com.lingosphinx.dictionary.domain.VocabularyEntry;
import com.lingosphinx.dictionary.dto.VocabularyEncounterDto;
import com.lingosphinx.dictionary.dto.VocabularyEntryDto;
import com.lingosphinx.dictionary.exception.ResourceNotFoundException;
import com.lingosphinx.dictionary.mapper.VocabularyEntryMapper;
import com.lingosphinx.dictionary.repository.DictionaryEntryRepository;
import com.lingosphinx.dictionary.repository.VocabularyEntryRepository;
import com.lingosphinx.dictionary.repository.VocabularyRepository;
import com.lingosphinx.dictionary.repository.VocabularySourceRepository;
import com.lingosphinx.dictionary.repository.WordFormRepository;
import com.lingosphinx.dictionary.utility.EntitySyncUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class VocabularyEntryServiceImpl implements VocabularyEntryService {

    private final VocabularyEntryRepository vocabularyEntryRepository;
    private final VocabularyRepository vocabularyRepository;
    private final VocabularySourceRepository vocabularySourceRepository;
    private final DictionaryEntryRepository dictionaryEntryRepository;
    private final WordFormRepository wordFormRepository;
    private final VocabularyEntryMapper vocabularyEntryMapper;

    @Override
    public VocabularyEntryDto create(VocabularyEntryDto vocabularyEntryDto) {
        var vocabularyEntry = vocabularyEntryMapper.toEntity(vocabularyEntryDto);
        vocabularyEntry.setVocabulary(vocabularyRepository.getReferenceById(vocabularyEntryDto.getVocabulary().getId()));
        vocabularyEntry.setDictionaryEntry(dictionaryEntryRepository.getReferenceById(vocabularyEntryDto.getDictionaryEntry().getId()));
        var savedVocabularyEntry = vocabularyEntryRepository.save(vocabularyEntry);
        log.info("VocabularyEntry created with id: {}", savedVocabularyEntry.getId());
        return vocabularyEntryMapper.toDto(savedVocabularyEntry);
    }

    @Override
    @Transactional(readOnly = true)
    public VocabularyEntryDto readById(Long id) {
        var vocabularyEntry = vocabularyEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("VocabularyEntry not found"));
        log.info("VocabularyEntry found with id: {}", id);
        return vocabularyEntryMapper.toDto(vocabularyEntry);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VocabularyEntryDto> readAll() {
        log.info("Reading all vocabularyEntries");
        return vocabularyEntryRepository.findAll().stream()
                .map(vocabularyEntryMapper::toDto)
                .toList();
    }

    @Override
    public VocabularyEntryDto update(Long id, VocabularyEntryDto vocabularyEntryDto) {
        var existingVocabularyEntry = vocabularyEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("VocabularyEntry not found"));
        vocabularyEntryMapper.updateEntityFromDto(vocabularyEntryDto, existingVocabularyEntry);
        existingVocabularyEntry.setDictionaryEntry(dictionaryEntryRepository.getReferenceById(vocabularyEntryDto.getDictionaryEntry().getId()));
        EntitySyncUtils.syncChildEntities(existingVocabularyEntry.getEncounters(), vocabularyEntryDto.getEncounters(),
                VocabularyEncounter::getId,
                VocabularyEncounterDto::getId,
                vocabularyEntryMapper::toEntity,
                vocabularyEncounter -> vocabularyEncounter.setEntry(existingVocabularyEntry),
                (dto, entity) -> {
                    vocabularyEntryMapper.updateEntityFromDto(dto, entity);
                    entity.setWordForm(wordFormRepository.getReferenceById(dto.getWordForm().getId()));
                    entity.setSource(vocabularySourceRepository.getReferenceById(dto.getSource().getId()));
                }
        );
        vocabularyEntryRepository.flush();
        log.info("VocabularyEntry updated with id: {}", id);
        return vocabularyEntryMapper.toDto(existingVocabularyEntry);
    }

    @Override
    public void delete(Long id) {
        vocabularyEntryRepository.deleteById(id);
        log.info("VocabularyEntry deleted with id: {}", id);
    }
}