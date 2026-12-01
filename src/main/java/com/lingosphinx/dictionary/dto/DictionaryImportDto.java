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
public class DictionaryImportDto {

    /** Path of the JSONL file, relative to the import base path. */
    @NotBlank
    private String source;
    /** Name of the dictionary in the database. */
    @NotBlank
    private String target;
}
