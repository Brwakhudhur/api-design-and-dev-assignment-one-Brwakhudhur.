package pettopia.api.com.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO for inventory pressure/stock-out risk data.
 * Represents a single product's inventory status with risk classification.
 */
public record InventoryPressureDto(
    @JsonProperty("product_id")
    Integer productId,

    @JsonProperty("name")
    String name,

    @JsonProperty("stock_level")
    int stockLevel,

    @JsonProperty("velocity_7d")
    int velocity7d,

    @JsonProperty("days_of_cover")
    Double daysOfCover,

    @JsonProperty("risk")
    String risk
) {}

