package com.lingosphinx.dictionary.repository;

import com.lingosphinx.dictionary.domain.Dictionary;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class DictionarySpecifications {
    public static Specification<Dictionary> nameIn(List<String> names) {
        var lowerNames = names.stream().map(String::toLowerCase).toList();
        return (root, query, cb) -> cb.lower(root.get("name")).in(lowerNames);
    }
}
