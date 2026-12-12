package dev.erizo.firewall.infrastructure.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Writes and reads the list-valued columns that are stored as JSON text. */
final class JsonColumns {

    private final ObjectMapper objectMapper = new ObjectMapper();

    String write(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException cause) {
            throw new IllegalStateException("Could not store a JSON column", cause);
        }
    }

    <T> T read(String column, TypeReference<T> type) {
        try {
            return objectMapper.readValue(column, type);
        } catch (JsonProcessingException cause) {
            throw new IllegalStateException("A stored JSON column is not readable", cause);
        }
    }
}
