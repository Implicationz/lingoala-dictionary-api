package com.lingosphinx.dictionary.domain;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

class WordFrequencyDeserializer extends JsonDeserializer<WordFrequency> {
    @Override
    public WordFrequency deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        return WordFrequency.valueOf(p.getIntValue());
    }
}
