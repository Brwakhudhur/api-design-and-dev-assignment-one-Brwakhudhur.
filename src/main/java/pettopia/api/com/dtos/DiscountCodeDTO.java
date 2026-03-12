package pettopia.api.com.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import pettopia.api.com.entities.DiscountCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO for discount code responses
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DiscountCodeDTO {
    private Integer discountId;
    private String code;
    private String description;
    private DiscountCode.DiscountType discountType;
    private BigDecimal discountValue;
    private LocalDate startDate;
    private LocalDate expiryDate;
    private Integer usageLimit;
    private Integer usedCount;
    private Boolean active;
}

