package com.lingosphinx.dictionary.dto;

import com.lingosphinx.dictionary.domain.Notation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WordDto {

    private Notation notation;
}
