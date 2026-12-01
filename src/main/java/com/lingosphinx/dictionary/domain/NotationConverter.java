package com.lingosphinx.dictionary.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class NotationConverter implements AttributeConverter<Notation, String> {
    @Override
    public String convertToDatabaseColumn(Notation attribute) {
        return attribute != null ? attribute.getValue() : null;
    }

    @Override
    public Notation convertToEntityAttribute(String dbData) {
        return dbData != null ? Notation.valueOf(dbData) : null;
    }
}
