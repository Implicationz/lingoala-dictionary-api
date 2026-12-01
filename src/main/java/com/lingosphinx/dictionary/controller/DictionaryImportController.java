package com.lingosphinx.dictionary.controller;

import com.lingosphinx.dictionary.dto.DictionaryImportDto;
import com.lingosphinx.dictionary.service.DictionaryImportService;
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
@RequestMapping("/dictionary-import")
@RequiredArgsConstructor
@Tag(name = "DictionaryImport API")
public class DictionaryImportController {

    private final DictionaryImportService dictionaryImportService;

    @PostMapping
    public ResponseEntity<DictionaryImportDto> create(@RequestBody @Valid DictionaryImportDto dictionaryImportDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(dictionaryImportService.create(dictionaryImportDto));
    }
}
