package com.lingosphinx.dictionary.service;

import com.lingosphinx.dictionary.domain.Vocabulary;
import com.lingosphinx.dictionary.dto.VocabularyDto;
import com.lingosphinx.dictionary.mapper.VocabularyMapper;
import com.lingosphinx.dictionary.repository.DictionaryRepository;
import com.lingosphinx.dictionary.repository.VocabularyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class UserVocabularyServiceImpl implements UserVocabularyService {

    private final VocabularyLearnerService vocabularyLearnerService;
    private final DictionaryRepository dictionaryRepository;
    private final VocabularyRepository vocabularyRepository;
    private final VocabularyMapper vocabularyMapper;

    @Override
    public CreateResult create(VocabularyDto vocabularyDto) {
        var learner = vocabularyLearnerService.registerCurrent();
        var dictionary = dictionaryRepository.getReferenceById(vocabularyDto.getDictionary().getId());

        var existing = vocabularyRepository.findByLearnerAndDictionary(learner, dictionary);
        if (existing.isPresent()) {
            log.info("Vocabulary already exists for learner '{}' and dictionary '{}'", learner.getId(), dictionary.getId());
            return new CreateResult(vocabularyMapper.toDto(existing.get()), false);
        }

        var vocabulary = Vocabulary.builder()
                .learner(learner)
                .dictionary(dictionary)
                .entries(new ArrayList<>())
                .build();
        var saved = vocabularyRepository.save(vocabulary);
        log.info("Vocabulary created for learner '{}' and dictionary '{}': id={}", learner.getId(), dictionary.getId(), saved.getId());
        return new CreateResult(vocabularyMapper.toDto(saved), true);
    }
}
