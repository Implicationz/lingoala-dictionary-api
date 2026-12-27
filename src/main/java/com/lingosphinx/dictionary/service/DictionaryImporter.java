package com.lingosphinx.dictionary.service;

import com.lingosphinx.dictionary.domain.Dictionary;
import com.lingosphinx.dictionary.domain.DictionaryEntry;
import com.lingosphinx.dictionary.domain.DictionaryHeadword;
import com.lingosphinx.dictionary.domain.Lexeme;
import com.lingosphinx.dictionary.domain.Lexicon;
import com.lingosphinx.dictionary.domain.Notation;
import com.lingosphinx.dictionary.dto.DictionaryEntryDto;
import com.lingosphinx.dictionary.exception.ResourceNotFoundException;
import com.lingosphinx.dictionary.mapper.DictionaryEntryMapper;
import com.lingosphinx.dictionary.repository.DictionaryEntryRepository;
import com.lingosphinx.dictionary.repository.DictionaryHeadwordRepository;
import com.lingosphinx.dictionary.repository.LexemeRepository;
import com.lingosphinx.dictionary.repository.LexiconRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class DictionaryImporter {

    private final DictionaryEntryMapper dictionaryEntryMapper;
    private final DictionaryEntryRepository dictionaryEntryRepository;
    private final DictionaryHeadwordRepository dictionaryHeadwordRepository;
    private final LexemeRepository lexemeRepository;
    private final LexiconRepository lexiconRepository;

    /**
     * Imports one chunk in its own transaction. Lexemes, headwords and existing entries are prefetched
     * in bulk, so each chunk costs a fixed number of queries instead of several per entry.
     *
     * @return the number of entries inserted; the others already existed or are duplicates within the chunk
     */
    @Transactional
    public long importChunk(Dictionary dictionary, List<DictionaryEntryDto> chunk) {
        var entries = chunk.stream().map(this::toNewEntity).toList();

        // Lexemes must be imported beforehand by the LexiconImport.
        var lexicon = findLexicon(dictionary);
        var lexemes = findLexemes(lexicon, entries);
        var found = new ArrayList<DictionaryEntry>(entries.size());
        for (var entry : entries) {
            var ref = LexemeRef.of(entry.getLexeme());
            var lexeme = lexemes.get(ref);
            if (lexeme == null) {
                log.warn("Skipping entry for '{}' ({}): lexeme not found. Import the lexicon first.",
                        ref.notation().getValue(), ref.partOfSpeechName());
                continue;
            }
            entry.setLexeme(lexeme);
            found.add(entry);
        }

        var headwords = resolveHeadwords(dictionary, found);

        // The import lists entries, not headwords, so several entries may share one headword.
        var seen = new HashSet<EntryKey>();
        for (var existing : dictionaryEntryRepository.findByHeadwordIn(List.copyOf(headwords.values()))) {
            seen.add(new EntryKey(existing.getHeadword().getId(), existing.getLexeme().getId()));
        }

        var toInsert = new ArrayList<DictionaryEntry>(entries.size());
        for (var entry : found) {
            var headword = headwords.get(entry.getHeadword().getTitle());
            if (!seen.add(new EntryKey(headword.getId(), entry.getLexeme().getId()))) {
                continue;
            }
            entry.setHeadword(headword);
            if (entry.getSenses() != null) {
                entry.getSenses().forEach(sense -> {
                    sense.setId(null);
                    sense.setEntry(entry);
                });
            }
            toInsert.add(entry);
        }

        dictionaryEntryRepository.saveAll(toInsert);
        return toInsert.size();
    }

    private DictionaryEntry toNewEntity(DictionaryEntryDto entryDto) {
        var entry = dictionaryEntryMapper.toEntity(entryDto);
        entry.setId(null);
        return entry;
    }

    private Map<LexemeRef, Lexeme> findLexemes(Lexicon lexicon, List<DictionaryEntry> entries) {
        var notations = entries.stream().map(entry -> entry.getLexeme().getWord().getNotation())
                .collect(Collectors.toSet());
        var lexemes = new HashMap<LexemeRef, Lexeme>();
        lexemeRepository.findByLexiconAndWordNotationIn(lexicon, notations)
                .forEach(lexeme -> lexemes.put(LexemeRef.of(lexeme), lexeme));
        return lexemes;
    }

    private Lexicon findLexicon(Dictionary dictionary) {
        return lexiconRepository.findByLanguage(dictionary.getLanguage())
                .orElseThrow(() -> new ResourceNotFoundException("Lexicon not found for language: "
                        + dictionary.getLanguage() + ". Import the lexicon first."));
    }

    private Map<String, DictionaryHeadword> resolveHeadwords(Dictionary dictionary, List<DictionaryEntry> entries) {
        var refs = new LinkedHashMap<String, DictionaryHeadword>();
        entries.forEach(entry -> refs.putIfAbsent(entry.getHeadword().getTitle(), entry.getHeadword()));

        var resolved = new HashMap<String, DictionaryHeadword>();
        dictionaryHeadwordRepository.findByDictionaryAndTitleIn(dictionary, refs.keySet())
                .forEach(headword -> resolved.put(headword.getTitle(), headword));

        var missing = refs.entrySet().stream()
                .filter(entry -> !resolved.containsKey(entry.getKey()))
                .map(Map.Entry::getValue)
                .toList();
        missing.forEach(headword -> {
            headword.setId(null);
            headword.setDictionary(dictionary);
            // Entries are saved individually, so no entries cascade from the headword.
            headword.setEntries(new ArrayList<>());
        });
        dictionaryHeadwordRepository.saveAll(missing)
                .forEach(headword -> resolved.put(headword.getTitle(), headword));
        return resolved;
    }

    private record LexemeRef(Notation notation, String partOfSpeechName) {
        static LexemeRef of(Lexeme lexeme) {
            return new LexemeRef(lexeme.getWord().getNotation(), lexeme.getPartOfSpeech().getName());
        }
    }

    private record EntryKey(Long headwordId, Long lexemeId) {
    }
}
