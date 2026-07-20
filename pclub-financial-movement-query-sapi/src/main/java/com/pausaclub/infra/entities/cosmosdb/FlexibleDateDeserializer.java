package com.pausaclub.infra.entities.cosmosdb;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FlexibleDateDeserializer extends JsonDeserializer<String> {

    @Override
    public String deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonToken token = p.currentToken();
        if (token == JsonToken.VALUE_STRING) {
            return p.getText();
        } else if (token == JsonToken.START_ARRAY) {
            List<Integer> values = new ArrayList<>();
            while (p.nextToken() != JsonToken.END_ARRAY) {
                values.add(p.getIntValue());
            }
            if (values.size() == 3) {
                return String.format("%04d-%02d-%02d", values.get(0), values.get(1), values.get(2));
            } else if (values.size() >= 6) {
                return String.format("%04d-%02d-%02dT%02d:%02d:%02d",
                        values.get(0), values.get(1), values.get(2),
                        values.get(3), values.get(4), values.get(5));
            }
        }
        return null;
    }
}
