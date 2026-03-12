package pettopia.api.com.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pettopia.api.com.dtos.ProductDiscoverRequest;
import pettopia.api.com.dtos.ProductDiscoverResponseDTO;
import pettopia.api.com.service.JsonSchemaValidator;
import pettopia.api.com.service.ProductDiscoveryService;

import java.util.List;

/**
 * Enhanced Product Discovery Controller with JSON Schema Validation
 * This version validates incoming JSON payloads against a schema
 */
@RestController
@RequestMapping("/api/products/v2")
public class ProductDiscoveryControllerV2 {

    @Autowired
    private ProductDiscoveryService discoveryService;

    @Autowired
    private JsonSchemaValidator jsonSchemaValidator;

    /**
     * Discover products with JSON Schema validation
     * Accepts POST with JSON body for complex filtering
     *
     * Example Request Body:
     * {
     *   "q": "dog",
     *   "categoryId": 1,
     *   "minPrice": 10.0,
     *   "maxPrice": 100.0,
     *   "minRating": 3.5,
     *   "minReviewCount": 5,
     *   "sort": "trending",
     *   "page": 0,
     *   "size": 20
     * }
     */
    @PostMapping("/discover")
    public ResponseEntity<?> discoverWithValidation(@RequestBody String requestJson) {
        try {
            // Validate JSON against schema
            List<String> errors = jsonSchemaValidator.validateProductDiscoverJson(requestJson);

            if (!errors.isEmpty()) {
                return ResponseEntity.badRequest().body(
                        new ValidationErrorResponse("Invalid product discover request", errors)
                );
            }

            // Convert validated JSON to ProductDiscoverRequest object
            ObjectMapper objectMapper = new ObjectMapper();
            ProductDiscoverRequest req = objectMapper.readValue(requestJson, ProductDiscoverRequest.class);

            // Execute discovery with validated parameters
            ProductDiscoverResponseDTO result = discoveryService.discover(
                    req.getQ(),
                    req.getCategoryId(),
                    req.getMinPrice(),
                    req.getMaxPrice(),
                    req.getMinRating(),
                    req.getMinReviewCount(),
                    req.getSort() != null ? req.getSort() : "default",
                    req.getPage() != null ? req.getPage() : 0,
                    req.getSize() != null ? req.getSize() : 20
            );

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    new ValidationErrorResponse("Invalid JSON format", List.of(e.getMessage()))
            );
        }
    }

    /**
     * Test endpoint to validate the entire request including all parameters
     * This validates: minPrice, maxPrice, minRating, size, sort, etc.
     */
    @PostMapping("/validate-sort")
    public ResponseEntity<?> validateSort(@RequestBody String requestJson) {
        try {
            // Validate entire JSON against schema (checks minPrice >= 0, minRating <= 5, size <= 100, etc.)
            List<String> errors = jsonSchemaValidator.validateProductDiscoverJson(requestJson);

            if (!errors.isEmpty()) {
                return ResponseEntity.badRequest().body(
                        new ValidationErrorResponse("Invalid request parameters", errors)
                );
            }

            // Extract sort value from validated JSON
            ObjectMapper objectMapper = new ObjectMapper();
            com.fasterxml.jackson.databind.JsonNode jsonNode = objectMapper.readTree(requestJson);
            String sort = jsonNode.has("sort") ? jsonNode.get("sort").asText() : "default";

            return ResponseEntity.ok(new SortValidationResponse(
                    true,
                    sort,
                    "Valid request - all parameters pass schema validation"
            ));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                    new ValidationErrorResponse("Invalid JSON format", List.of(e.getMessage()))
            );
        }
    }

    /**
     * Response class for validation errors
     */
    static class ValidationErrorResponse {
        private final String message;
        private final List<String> errors;

        public ValidationErrorResponse(String message, List<String> errors) {
            this.message = message;
            this.errors = errors;
        }

        public String getMessage() {
            return message;
        }

        public List<String> getErrors() {
            return errors;
        }
    }


    /**
     * Response class for sort validation
     */
    static class SortValidationResponse {
        private final boolean valid;
        private final String sort;
        private final String message;

        public SortValidationResponse(boolean valid, String sort, String message) {
            this.valid = valid;
            this.sort = sort;
            this.message = message;
        }

        public boolean isValid() {
            return valid;
        }

        public String getSort() {
            return sort;
        }

        public String getMessage() {
            return message;
        }
    }
}

