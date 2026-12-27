package com.lingosphinx.dictionary.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class WordFrequencyConverter implements AttributeConverter<WordFrequency, Integer> {
    @Override
    public Integer convertToDatabaseColumn(WordFrequency attribute) {
        return attribute != null ? attribute.getValue() : null;
    }

    @Override
    public WordFrequency convertToEntityAttribute(Integer dbData) {
        return dbData != null ? WordFrequency.valueOf(dbData) : null;
    }
}
