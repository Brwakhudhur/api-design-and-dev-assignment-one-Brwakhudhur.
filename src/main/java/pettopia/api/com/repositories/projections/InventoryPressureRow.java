package pettopia.api.com.repositories.projections;

/**
 * Projection for inventory pressure calculations.
 * Returns key metrics needed for stock-out risk assessment.
 */
public interface InventoryPressureRow {
    Integer getProductId();
    String getName();
    Integer getStockLevel();
    Integer getUnitsSold7d();
}

