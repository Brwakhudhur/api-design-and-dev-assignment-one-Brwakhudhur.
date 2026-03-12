package pettopia.api.com.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service for JSON Schema validation using networknt validator
 */
@Service
public class JsonSchemaValidator {

    private final JsonSchema productDiscoverSchema;
    private final ObjectMapper objectMapper;

    public JsonSchemaValidator() {
        this.objectMapper = new ObjectMapper();
        try {
            // Load product discover schema
            InputStream schemaStream = new ClassPathResource("schemas/product-discover-schema.json").getInputStream();
            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
            this.productDiscoverSchema = factory.getSchema(schemaStream);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load JSON schemas", e);
        }
    }

    /**
     * Validate JSON against product discover schema
     */
    public List<String> validateProductDiscoverJson(String json) {
        List<String> errors = new ArrayList<>();
        try {
            JsonNode jsonNode = objectMapper.readTree(json);
            Set<ValidationMessage> validationMessages = productDiscoverSchema.validate(jsonNode);

            if (!validationMessages.isEmpty()) {
                errors = validationMessages.stream()
                        .map(ValidationMessage::getMessage)
                        .collect(Collectors.toList());
            }
        } catch (Exception e) {
            errors.add("Invalid JSON format: " + e.getMessage());
        }
        return errors;
    }

    /**
     * Validate specific sort parameter
     */
    public boolean isValidSort(String sort) {
        if (sort == null || sort.isBlank()) {
            return false;
        }
        String normalized = sort.trim().toLowerCase();
        return normalized.equals("default") ||
               normalized.equals("priceasc") ||
               normalized.equals("pricedesc") ||
               normalized.equals("rating") ||
               normalized.equals("trending");
    }
}

