package pettopia.api.com.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pettopia.api.com.dtos.VipMembershipResponseDto;
import pettopia.api.com.entities.Customer;
import pettopia.api.com.entities.VipMembership;
import pettopia.api.com.enums.VipStatus;
import pettopia.api.com.exceptions.CustomerNotFoundException;
import pettopia.api.com.exceptions.VipMembershipConflictException;
import pettopia.api.com.exceptions.VipMembershipNotFoundException;
import pettopia.api.com.repositories.CustomerRepository;
import pettopia.api.com.repositories.VipMembershipRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class VipMembershipService {

    private static final BigDecimal DEFAULT_DISCOUNT_RATE = new BigDecimal("10.00");
    private static final boolean DEFAULT_FREE_DELIVERY = true;

    private final VipMembershipRepository vipMembershipRepository;
    private final CustomerRepository customerRepository;

    public VipMembershipService(VipMembershipRepository vipMembershipRepository,
                                CustomerRepository customerRepository) {
        this.vipMembershipRepository = vipMembershipRepository;
        this.customerRepository = customerRepository;
    }

    public VipMembershipResponseDto upgradeCustomerToVip(Long customerId) {
        Customer customer = findCustomerOrThrow(customerId);

        VipMembership existing = vipMembershipRepository.findByCustomerCustomerId(customerId).orElse(null);
        if (existing != null && isMembershipActiveNow(existing)) {
            throw new VipMembershipConflictException("Customer already has an active VIP membership");
        }

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusMonths(12);

        VipMembership membership = existing != null ? existing : new VipMembership();
        membership.setCustomer(customer);
        membership.setStatus(VipStatus.ACTIVE);
        membership.setStartDate(startDate);
        membership.setEndDate(endDate);
        membership.setDiscountRate(DEFAULT_DISCOUNT_RATE);
        membership.setFreeDelivery(DEFAULT_FREE_DELIVERY);

        VipMembership saved = vipMembershipRepository.save(membership);
        return toResponseDto(saved, "Customer upgraded to VIP successfully");
    }

    public VipMembershipResponseDto getVipStatus(Long customerId) {
        VipMembership membership = vipMembershipRepository.findByCustomerCustomerId(customerId).orElse(null);
        if (membership == null) {
            return VipMembershipResponseDto.builder()
                    .customerId(customerId)
                    .vipStatus("NONE")
                    .message("Customer is not a VIP member")
                    .build();
        }

        if (membership.getStatus() == VipStatus.ACTIVE && LocalDate.now().isAfter(membership.getEndDate())) {
            membership.setStatus(VipStatus.EXPIRED);
            vipMembershipRepository.save(membership);
        }

        return toResponseDto(membership, "VIP membership status retrieved successfully");
    }

    public VipMembershipResponseDto cancelVipMembership(Long customerId) {
        VipMembership membership = vipMembershipRepository.findByCustomerCustomerId(customerId)
                .orElseThrow(() -> new VipMembershipNotFoundException("VIP membership not found for customerId=" + customerId));

        if (membership.getStatus() == VipStatus.CANCELLED) {
            return toResponseDto(membership, "VIP membership is already cancelled");
        }

        membership.setStatus(VipStatus.CANCELLED);
        VipMembership saved = vipMembershipRepository.save(membership);
        return toResponseDto(saved, "VIP membership cancelled successfully");
    }

    public List<VipMembershipResponseDto> getAllVipMembers() {
        return vipMembershipRepository.findAll().stream()
                .peek(this::markExpiredIfNeeded)
                .map(m -> toResponseDto(m, "VIP member record"))
                .toList();
    }

    public boolean isCustomerVip(Long customerId) {
        return vipMembershipRepository.findByCustomerCustomerId(customerId)
                .map(this::isMembershipActiveNow)
                .orElse(false);
    }

    private Customer findCustomerOrThrow(Long customerId) {
        Integer internalId = toInternalCustomerId(customerId);
        return customerRepository.findById(internalId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found for customerId=" + customerId));
    }

    private Integer toInternalCustomerId(Long customerId) {
        if (customerId == null || customerId <= 0 || customerId > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("customerId must be a positive number within integer range");
        }
        return customerId.intValue();
    }

    private void markExpiredIfNeeded(VipMembership membership) {
        if (membership.getStatus() == VipStatus.ACTIVE && LocalDate.now().isAfter(membership.getEndDate())) {
            membership.setStatus(VipStatus.EXPIRED);
            vipMembershipRepository.save(membership);
        }
    }

    private boolean isMembershipActiveNow(VipMembership membership) {
        return membership.getStatus() == VipStatus.ACTIVE
                && !LocalDate.now().isAfter(membership.getEndDate());
    }

    private VipMembershipResponseDto toResponseDto(VipMembership membership, String message) {
        String customerName = membership.getCustomer() == null
                ? null
                : (nullToEmpty(membership.getCustomer().getFirstName()) + " "
                + nullToEmpty(membership.getCustomer().getLastName())).trim();

        return VipMembershipResponseDto.builder()
                .customerId(membership.getCustomer() == null ? null : Long.valueOf(membership.getCustomer().getCustomerId()))
                .customerName(customerName.isBlank() ? null : customerName)
                .vipStatus(membership.getStatus().name())
                .startDate(membership.getStartDate())
                .endDate(membership.getEndDate())
                .discountRate(membership.getDiscountRate())
                .freeDelivery(membership.getFreeDelivery())
                .message(message)
                .build();
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
