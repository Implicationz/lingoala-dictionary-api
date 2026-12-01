package com.lingosphinx.dictionary.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LexiconImportDto {

    /** Path of the JSONL file, relative to the import base path. */
    @NotBlank
    private String source;
    /** Currently unused. Reserved for later use. */
    private String target;
}
