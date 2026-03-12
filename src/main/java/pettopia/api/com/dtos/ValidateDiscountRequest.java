package pettopia.api.com.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request DTO for validating discount codes
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ValidateDiscountRequest {

    @NotBlank(message = "Discount code is required")
    private String code;

    @NotNull(message = "Order total is required")
    @Positive(message = "Order total must be positive")
    private BigDecimal orderTotal;
}

