package com.lingosphinx.dictionary.domain;

import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

class WordFrequencySerializer extends JsonSerializer<WordFrequency> {
    @Override
    public void serialize(WordFrequency value, com.fasterxml.jackson.core.JsonGenerator gen, SerializerProvider serializers) throws IOException {
        gen.writeNumber(value.getValue());
    }
}
