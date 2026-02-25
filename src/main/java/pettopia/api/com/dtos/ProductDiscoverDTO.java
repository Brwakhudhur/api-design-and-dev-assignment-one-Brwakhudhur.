package pettopia.api.com.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;

public class ProductDiscoverDTO {
    private Integer productId;
    private String name;
    private String description;

    private BigDecimal price;
    private BigDecimal discountPrice;

    private Integer categoryId;
    private String categoryName;

    private double averageRating;
    private long reviewCount;
    private long unitsSoldLast30Days;

    public Integer getProductId() { return productId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public BigDecimal getDiscountPrice() { return discountPrice; }
    public Integer getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public double getAverageRating() { return averageRating; }
    public long getReviewCount() { return reviewCount; }
    public long getUnitsSoldLast30Days() { return unitsSoldLast30Days; }

    private String thumbUrl;

    public String getThumbUrl() { return thumbUrl; }
    public void setThumbUrl(String thumbUrl) { this.thumbUrl = thumbUrl; }




    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Double trendingScore;

    public void setProductId(Integer productId) { this.productId = productId; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public void setDiscountPrice(BigDecimal discountPrice) { this.discountPrice = discountPrice; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }
    public void setReviewCount(long reviewCount) { this.reviewCount = reviewCount; }
    public void setUnitsSoldLast30Days(long unitsSoldLast30Days) { this.unitsSoldLast30Days = unitsSoldLast30Days; }
}
