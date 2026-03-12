package pettopia.api.com.service;

import org.springframework.stereotype.Service;
import pettopia.api.com.dtos.InventoryPressureDto;
import pettopia.api.com.repositories.ProductRepository;
import pettopia.api.com.repositories.projections.InventoryPressureRow;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for computing inventory pressure (stock-out risk) metrics.
 *
 * Risk Classification:
 * - HIGH:   stock_level <= 0 (stockout, regardless of velocity)
 *           OR velocity > 0 AND days_of_cover < 3
 * - MEDIUM: velocity > 0 AND days_of_cover >= 3 AND days_of_cover < 7
 *           OR velocity == 0 AND stock_level <= 5 (low-stock fallback)
 * - LOW:    velocity > 0 AND days_of_cover >= 7
 *           OR velocity == 0 AND stock_level > 5
 *
 * Field Handling:
 * - stock_level:   null or missing treated as 0
 * - velocity_7d:   units sold in last N days, only completed orders (shipped, delivered)
 * - days_of_cover: stock / (velocity / days); null when velocity == 0 (undefined)
 * - Inactive or discontinued products are excluded
 *
 * Sorting: HIGH first, then MEDIUM, then LOW.
 *          Within same risk: lowest days_of_cover first (most urgent).
 *          Tie-break: productId ascending.
 */
@Service
public class InventoryPressureService {

    private static final int LOW_STOCK_FALLBACK_THRESHOLD = 5;

    private final ProductRepository productRepository;

    public InventoryPressureService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Get inventory pressure data filtered by risk levels.
     *
     * @param requestedRisks Set of risk levels to include (HIGH, MEDIUM, LOW). If empty, return all.
     * @param days Number of days to look back for velocity calculation (default 7)
     * @param completedStatuses Order statuses to count as completed sales (e.g., SHIPPED, DELIVERED)
     * @return List of InventoryPressureDto sorted by risk severity and urgency
     */
    public List<InventoryPressureDto> getInventoryPressure(
            Set<String> requestedRisks,
            int days,
            List<String> completedStatuses
    ) {
        if (days <= 0) {
            throw new IllegalArgumentException("days must be greater than 0");
        }

        LocalDateTime since = LocalDateTime.now().minusDays(days);

        List<InventoryPressureRow> rows = productRepository.findInventoryPressure(since, completedStatuses, days);

        return rows.stream()
            .map(r -> calculateRisk(r, days))
            .filter(dto -> requestedRisks.isEmpty() || requestedRisks.contains(dto.risk()))
            .sorted(this::compareByRiskPriority)
            .collect(Collectors.toList());
    }

    /**
     * Transform a database row into DTO with risk classification.
     */
    private InventoryPressureDto calculateRisk(InventoryPressureRow row, int days) {
        int stock = normalizeStock(row.getStockLevel());
        int velocity = safeInt(row.getUnitsSold7d());

        // Days of cover = stock / (velocity / days). Null when velocity is zero.
        Double daysOfCover = (velocity == 0)
                ? null
                : round2(stock / ((double) velocity / days));

        String risk = classifyRisk(stock, velocity, daysOfCover);

        return new InventoryPressureDto(
            row.getProductId(),
            row.getName(),
            stock,
            velocity,
            daysOfCover,
            risk
        );
    }

    /**
     * Classify inventory risk based on stock level, velocity, and days of cover.
     */
    private String classifyRisk(int stock, int velocity, Double daysOfCover) {
        // Immediate stock-out is always high risk.
        if (stock <= 0) {
            return "HIGH";
        }

        // With no recent sales signal, flag low stock as medium for operational attention.
        if (velocity == 0) {
            return stock <= LOW_STOCK_FALLBACK_THRESHOLD ? "MEDIUM" : "LOW";
        }

        if (daysOfCover != null && daysOfCover < 3) {
            return "HIGH";
        }

        if (daysOfCover != null && daysOfCover < 7) {
            return "MEDIUM";
        }

        return "LOW";
    }

    private int compareByRiskPriority(InventoryPressureDto a, InventoryPressureDto b) {
        int riskOrder = Integer.compare(riskRank(a.risk()), riskRank(b.risk()));
        if (riskOrder != 0) {
            return riskOrder;
        }

        // Within same risk: products with lower days-of-cover are more urgent.
        Double ad = a.daysOfCover() == null ? Double.POSITIVE_INFINITY : a.daysOfCover();
        Double bd = b.daysOfCover() == null ? Double.POSITIVE_INFINITY : b.daysOfCover();
        int coverOrder = Double.compare(ad, bd);
        if (coverOrder != 0) {
            return coverOrder;
        }

        // Final stable tie-breaker.
        return Integer.compare(a.productId(), b.productId());
    }

    private int riskRank(String risk) {
        return switch (risk) {
            case "HIGH" -> 0;
            case "MEDIUM" -> 1;
            default -> 2;
        };
    }

    /**
     * Safe integer conversion (null -> 0).
     */
    private int safeInt(Integer value) {
        return value == null ? 0 : value;
    }

    /**
     * Stock normalization policy used project-wide for inventory-pressure logic.
     * Missing/null stock is treated as zero; negative values are clamped to zero.
     */
    private int normalizeStock(Integer value) {
        return Math.max(0, safeInt(value));
    }

    /**
     * Round to 2 decimal places.
     */
    private Double round2(Double value) {
        if (value == null) return null;
        return Math.round(value * 100.0) / 100.0;
    }
}
