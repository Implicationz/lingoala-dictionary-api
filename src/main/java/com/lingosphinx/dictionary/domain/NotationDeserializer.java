package com.lingosphinx.dictionary.domain;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

class NotationDeserializer extends JsonDeserializer<Notation> {
    @Override
    public Notation deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        return Notation.valueOf(p.getValueAsString());
    }
}
