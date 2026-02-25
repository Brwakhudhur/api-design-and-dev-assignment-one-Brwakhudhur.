package pettopia.api.com.repositories.projections;

import java.math.BigDecimal;

public interface ProductDiscoverRow {
    Integer getProductId();
    String getName();
    String getDescription();
    BigDecimal getPrice();
    BigDecimal getDiscountPrice();

    Integer getCategoryId();
    String getCategoryName();

    Double getAverageRating();
    Long getReviewCount();
    Long getUnitsSoldLast30Days();
    String getThumbUrl();
    Double getTrendingScore();




}
