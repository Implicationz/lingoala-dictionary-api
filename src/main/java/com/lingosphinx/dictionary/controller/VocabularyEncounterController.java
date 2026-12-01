package com.lingosphinx.dictionary.controller;


import com.lingosphinx.dictionary.dto.VocabularyEncounterDto;
import com.lingosphinx.dictionary.service.VocabularyEncounterService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vocabulary-encounter")
@RequiredArgsConstructor
@Tag(name = "VocabularyEncounter API")
public class VocabularyEncounterController {

    private final VocabularyEncounterService vocabularyEncounterService;

    @PostMapping
    public ResponseEntity<VocabularyEncounterDto> create(@RequestBody @Valid VocabularyEncounterDto vocabularyEncounter) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vocabularyEncounterService.create(vocabularyEncounter));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VocabularyEncounterDto> readById(@PathVariable Long id) {
        return ResponseEntity.ok(vocabularyEncounterService.readById(id));
    }

    @GetMapping
    public ResponseEntity<List<VocabularyEncounterDto>> readAll() {
        return ResponseEntity.ok(vocabularyEncounterService.readAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<VocabularyEncounterDto> update(@PathVariable Long id, @RequestBody @Valid VocabularyEncounterDto vocabularyEncounter) {
        return ResponseEntity.ok(vocabularyEncounterService.update(id, vocabularyEncounter));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        vocabularyEncounterService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
