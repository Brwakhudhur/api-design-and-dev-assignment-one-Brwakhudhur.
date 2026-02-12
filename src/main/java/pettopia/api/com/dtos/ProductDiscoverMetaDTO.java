package pettopia.api.com.dtos;

import java.math.BigDecimal;

public class ProductDiscoverMetaDTO {
    private String q;
    private Integer categoryId;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Double minRating;
    private Long minReviewCount;

    private String sort;

    private int page;
    private int size;
    private long totalElements;
    private int totalPages;

    public String getQ() { return q; }
    public Integer getCategoryId() { return categoryId; }
    public BigDecimal getMinPrice() { return minPrice; }
    public BigDecimal getMaxPrice() { return maxPrice; }
    public Double getMinRating() { return minRating; }
    public Long getMinReviewCount() { return minReviewCount; }
    public String getSort() { return sort; }
    public int getPage() { return page; }
    public int getSize() { return size; }
    public long getTotalElements() { return totalElements; }
    public int getTotalPages() { return totalPages; }

    public void setQ(String q) { this.q = q; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }
    public void setMaxPrice(BigDecimal maxPrice) { this.maxPrice = maxPrice; }
    public void setMinRating(Double minRating) { this.minRating = minRating; }
    public void setMinReviewCount(Long minReviewCount) { this.minReviewCount = minReviewCount; }
    public void setSort(String sort) { this.sort = sort; }
    public void setPage(int page) { this.page = page; }
    public void setSize(int size) { this.size = size; }
    public void setTotalElements(long totalElements) { this.totalElements = totalElements; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
}
