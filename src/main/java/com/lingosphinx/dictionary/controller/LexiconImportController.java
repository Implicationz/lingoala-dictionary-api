package com.lingosphinx.dictionary.controller;

import com.lingosphinx.dictionary.dto.LexiconImportDto;
import com.lingosphinx.dictionary.service.LexiconImportService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/lexicon-import")
@RequiredArgsConstructor
@Tag(name = "LexiconImport API")
public class LexiconImportController {

    private final LexiconImportService lexiconImportService;

    @PostMapping
    public ResponseEntity<LexiconImportDto> create(@RequestBody @Valid LexiconImportDto lexiconImportDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(lexiconImportService.create(lexiconImportDto));
    }
}
