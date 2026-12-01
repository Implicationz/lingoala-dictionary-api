package com.lingosphinx.dictionary.controller;


import com.lingosphinx.dictionary.dto.DictionaryEntryDto;
import com.lingosphinx.dictionary.service.DictionaryEntryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/dictionary-entry")
@RequiredArgsConstructor
@Tag(name = "DictionaryEntry API")
public class DictionaryEntryController {

    private final DictionaryEntryService dictionaryEntryService;

    @PostMapping
    public ResponseEntity<DictionaryEntryDto> create(@RequestBody @Valid DictionaryEntryDto dictionaryEntry) {
        return ResponseEntity.status(HttpStatus.CREATED).body(dictionaryEntryService.create(dictionaryEntry));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DictionaryEntryDto> readById(@PathVariable Long id) {
        return ResponseEntity.ok(dictionaryEntryService.readById(id));
    }

    @GetMapping
    public ResponseEntity<List<DictionaryEntryDto>> readAll() {
        return ResponseEntity.ok(dictionaryEntryService.readAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<DictionaryEntryDto> update(@PathVariable Long id, @RequestBody @Valid DictionaryEntryDto dictionaryEntry) {
        return ResponseEntity.ok(dictionaryEntryService.update(id, dictionaryEntry));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        dictionaryEntryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
