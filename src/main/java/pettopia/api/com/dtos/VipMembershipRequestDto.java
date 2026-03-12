package pettopia.api.com.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request DTO for VIP membership upgrade.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VipMembershipRequestDto {

    @NotNull(message = "customerId is required")
    private Long customerId;

    @DecimalMin(value = "0.0", inclusive = true, message = "discountRate must be >= 0")
    private BigDecimal discountRate;

    private Boolean freeDelivery;
}
