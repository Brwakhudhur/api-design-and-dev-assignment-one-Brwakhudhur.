package pettopia.api.com.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Response DTO for discount validation
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ValidateDiscountResponse {
    private Boolean valid;
    private String code;
    private String discountType;
    private BigDecimal discountValue;
    private BigDecimal originalPrice;
    private BigDecimal discountAmount;
    private BigDecimal discountedPrice;
    private String message;
}

