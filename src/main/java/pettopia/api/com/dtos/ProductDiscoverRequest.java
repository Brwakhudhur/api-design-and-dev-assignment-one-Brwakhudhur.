package pettopia.api.com.dtos;


import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class ProductDiscoverRequest {

    private String q;
    private Integer categoryId;

    @DecimalMin(value = "0.0", message = "minPrice must be >= 0")
    private BigDecimal minPrice;

    @DecimalMin(value = "0.0", message = "maxPrice must be >= 0")
    private BigDecimal maxPrice;

    @DecimalMin(value = "0.0", message = "minRating must be >= 0")
    @DecimalMax(value = "5.0", message = "minRating must be <= 5")
    private Double minRating;

    @Min(value = 0, message = "minReviewCount must be >= 0")
    private Long minReviewCount;

    private String sort = "default";

    @Min(value = 0, message = "page must be >= 0")
    private Integer page = 0;

    @Min(value = 1, message = "size must be >= 1")
    @Max(value = 100, message = "size must be <= 100")
    private Integer size = 20;

    @AssertTrue(message = "minPrice cannot be greater than maxPrice")
    public boolean isPriceRangeValid() {
        if (minPrice == null || maxPrice == null) return true;
        return minPrice.compareTo(maxPrice) <= 0;
    }

    // getters/setters
    public String getQ() { return q; }
    public void setQ(String q) { this.q = q; }

    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }

    public BigDecimal getMinPrice() { return minPrice; }
    public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }

    public BigDecimal getMaxPrice() { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice) { this.maxPrice = maxPrice; }

    public Double getMinRating() { return minRating; }
    public void setMinRating(Double minRating) { this.minRating = minRating; }

    public Long getMinReviewCount() { return minReviewCount; }
    public void setMinReviewCount(Long minReviewCount) { this.minReviewCount = minReviewCount; }

    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }

    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }

    public Integer getSize() { return size; }
    public void setSize(Integer size) { this.size = size; }
}
