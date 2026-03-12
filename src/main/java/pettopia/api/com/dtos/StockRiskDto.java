package pettopia.api.com.dtos;

/**
 * Decision-support view for stock at-risk products.
 * Combines current stock level, sales velocity, and days of cover to identify stockout risks.
 */
public class StockRiskDto {
    private Integer productId;
    private String name;
    private Integer currentStock;
    private Long unitsSoldLast7Days;
    private Double daysOfCover;
    private String riskLabel; // high, medium, low

    public StockRiskDto() {
    }

    public StockRiskDto(Integer productId, String name, Integer currentStock,
                        Long unitsSoldLast7Days, Double daysOfCover, String riskLabel) {
        this.productId = productId;
        this.name = name;
        this.currentStock = currentStock;
        this.unitsSoldLast7Days = unitsSoldLast7Days;
        this.daysOfCover = daysOfCover;
        this.riskLabel = riskLabel;
    }

    // Getters
    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCurrentStock() {
        return currentStock;
    }

    public void setCurrentStock(Integer currentStock) {
        this.currentStock = currentStock;
    }

    public Long getUnitsSoldLast7Days() {
        return unitsSoldLast7Days;
    }

    public void setUnitsSoldLast7Days(Long unitsSoldLast7Days) {
        this.unitsSoldLast7Days = unitsSoldLast7Days;
    }

    public Double getDaysOfCover() {
        return daysOfCover;
    }

    public void setDaysOfCover(Double daysOfCover) {
        this.daysOfCover = daysOfCover;
    }

    public String getRiskLabel() {
        return riskLabel;
    }

    public void setRiskLabel(String riskLabel) {
        this.riskLabel = riskLabel;
    }
}

