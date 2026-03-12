package pettopia.api.com.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import pettopia.api.com.enums.VipStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * VIP membership entity.
 */
@Entity
@Table(name = "vip_memberships")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VipMembership {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vip_id")
    private Long vipId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private VipStatus status;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "discount_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal discountRate;

    @Column(name = "free_delivery", nullable = false)
    private Boolean freeDelivery;
}
