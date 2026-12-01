package com.lingosphinx.dictionary.controller;

import com.lingosphinx.dictionary.dto.VocabularyDto;
import com.lingosphinx.dictionary.service.UserVocabularyService;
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
@RequestMapping("/me/vocabulary")
@RequiredArgsConstructor
@Tag(name = "UserVocabulary API")
public class UserVocabularyController {

    private final UserVocabularyService userVocabularyService;

    @PostMapping
    public ResponseEntity<VocabularyDto> create(@RequestBody @Valid VocabularyDto vocabulary) {
        var result = userVocabularyService.create(vocabulary);
        var status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(result.vocabulary());
    }
}
