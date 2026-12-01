package com.lingosphinx.dictionary.domain;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DictionaryImport {

    private String source;
    private String target;
}
