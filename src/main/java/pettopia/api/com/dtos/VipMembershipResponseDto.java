package pettopia.api.com.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Response DTO for VIP membership information.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VipMembershipResponseDto {

    private Long customerId;

    private String customerName;

    private String vipStatus;

    private LocalDate startDate;

    private LocalDate endDate;

    private BigDecimal discountRate;

    private Boolean freeDelivery;

    private String message;
}
