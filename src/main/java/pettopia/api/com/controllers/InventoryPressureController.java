package pettopia.api.com.controllers;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pettopia.api.com.dtos.InventoryPressureDto;
import pettopia.api.com.service.InventoryPressureService;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/reports")
public class InventoryPressureController {

    private final InventoryPressureService service;

    public InventoryPressureController(InventoryPressureService service) {
        this.service = service;
    }

    @GetMapping("/inventory-pressure")
    public ResponseEntity<Map<String, Object>> getInventoryPressure(
            @RequestParam(required = false) String risk,
            @RequestParam(defaultValue = "7") int days
    ) {
        Set<String> requestedRisks = parseRiskParameter(risk);

        // Keep these lowercase to match lower(...) status filtering in repository queries.
        List<String> completedStatuses = List.of("shipped", "delivered");

        List<InventoryPressureDto> items =
                service.getInventoryPressure(requestedRisks, days, completedStatuses);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("generatedAt", LocalDateTime.now());
        response.put("filters", Map.of(
                "risk", requestedRisks.isEmpty()
                        ? List.of("HIGH", "MEDIUM", "LOW")
                        : new ArrayList<>(requestedRisks),
                "days", days
        ));
        response.put("items", items);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(response);
    }

    private Set<String> parseRiskParameter(String riskParam) {
        if (riskParam == null || riskParam.trim().isEmpty()) {
            return new HashSet<>();
        }

        Set<String> valid = Set.of("HIGH", "MEDIUM", "LOW");
        Set<String> requested = new HashSet<>();

        for (String part : riskParam.split(",")) {
            String normalized = part.trim().toUpperCase();
            if (!valid.contains(normalized)) {
                throw new IllegalArgumentException(
                        "Invalid risk level: " + part + ". Valid values are: HIGH, MEDIUM, LOW"
                );
            }
            requested.add(normalized);
        }

        return requested;
    }
}