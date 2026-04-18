// JsonParser.java
package br.com.edutech.shared.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class JsonParser {

    private final ObjectMapper objectMapper;

    public JsonParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public <T> T parse(String json, Class<T> type) {
        try {
            return objectMapper.readValue(json, type);
        } catch (Exception e) {
            throw new IllegalArgumentException("JSON inválido: " + e.getMessage(), e);
        }
    }

    public <T> List<T> parseList(String json, Class<T> elementType) {
        try {
            var type = objectMapper.getTypeFactory()
                .constructCollectionType(List.class, elementType);
            return objectMapper.readValue(json, type);
        } catch (Exception e) {
            throw new IllegalArgumentException("JSON de lista inválido: " + e.getMessage(), e);
        }
    }

    public String toJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (Exception e) {
            throw new RuntimeException("Falha ao serializar objeto: " + e.getMessage(), e);
        }
    }
}