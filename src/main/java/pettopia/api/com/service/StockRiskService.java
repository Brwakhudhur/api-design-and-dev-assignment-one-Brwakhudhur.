package pettopia.api.com.service;

import org.springframework.stereotype.Service;
import pettopia.api.com.dtos.InventoryPressureDto;
import pettopia.api.com.dtos.StockRiskDto;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service for inventory management and stock risk analysis.
 * Provides decision-support data for admin/manager personnel.
 */
@Service
public class StockRiskService {

    private final InventoryPressureService inventoryPressureService;

    public StockRiskService(InventoryPressureService inventoryPressureService) {
        this.inventoryPressureService = inventoryPressureService;
    }

    /**
     * Legacy admin endpoint adapter.
     * Delegates to InventoryPressureService to keep risk logic consistent across endpoints.
     *
     * @return List of products sorted by risk (high first)
     */
    public List<StockRiskDto> getStockAtRisk() {
        List<InventoryPressureDto> unified = inventoryPressureService.getInventoryPressure(
                Set.of(),
                7,
                List.of("shipped", "delivered")
        );

        return unified.stream()
                .map(this::toStockRiskDto)
                .collect(Collectors.toList());
    }

    private StockRiskDto toStockRiskDto(InventoryPressureDto dto) {
        return new StockRiskDto(
                dto.productId(),
                dto.name(),
                dto.stockLevel(),
                (long) dto.velocity7d(),
                dto.daysOfCover(),
                dto.risk().toLowerCase()
        );
    }
}
