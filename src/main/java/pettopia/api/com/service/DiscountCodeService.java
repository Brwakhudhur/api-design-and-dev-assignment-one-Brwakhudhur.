package pettopia.api.com.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pettopia.api.com.dtos.DiscountCodeDTO;
import pettopia.api.com.dtos.ValidateDiscountRequest;
import pettopia.api.com.dtos.ValidateDiscountResponse;
import pettopia.api.com.entities.DiscountCode;
import pettopia.api.com.repositories.DiscountCodeRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing discount codes
 */
@Service
public class DiscountCodeService {

    @Autowired
    private DiscountCodeRepository discountRepository;

    /**
     * Get all discount codes
     */
    public List<DiscountCodeDTO> getAllDiscounts() {
        return discountRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get discount by ID
     */
    public DiscountCodeDTO getDiscountById(Integer id) {
        DiscountCode discount = discountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Discount code not found with ID: " + id));
        return convertToDTO(discount);
    }

    /**
     * Validate discount code and calculate discount
     */
    public ValidateDiscountResponse validateDiscount(ValidateDiscountRequest request) {
        // ✅ VALIDATION 1: Check for null order total
        if (request.getOrderTotal() == null) {
            return createInvalidResponse(request.getCode(), "Order total is required and cannot be null");
        }

        // ✅ VALIDATION 2: Check for negative order total
        if (request.getOrderTotal().compareTo(BigDecimal.ZERO) < 0) {
            return createInvalidResponse(request.getCode(), "Order total cannot be negative");
        }

        // ✅ VALIDATION 3: Check for zero order total
        if (request.getOrderTotal().compareTo(BigDecimal.ZERO) == 0) {
            return createInvalidResponse(request.getCode(), "Order total must be greater than zero");
        }

        // ✅ VALIDATION 4: Check for null or empty code
        if (request.getCode() == null || request.getCode().trim().isEmpty()) {
            return createInvalidResponse("", "Discount code is required");
        }

        // Find discount by code
        DiscountCode discount = discountRepository.findByCode(request.getCode().toUpperCase())
                .orElse(null);

        if (discount == null) {
            return createInvalidResponse(request.getCode(), "Discount code not found");
        }

        // Validate discount
        String validationError = validateDiscountCode(discount);
        if (validationError != null) {
            return createInvalidResponse(request.getCode(), validationError);
        }

        // Calculate discount
        BigDecimal discountAmount = calculateDiscountAmount(
                request.getOrderTotal(),
                discount.getDiscountType(),
                discount.getDiscountValue()
        );

        BigDecimal finalPrice = request.getOrderTotal().subtract(discountAmount);

        ValidateDiscountResponse response = new ValidateDiscountResponse();
        response.setValid(true);
        response.setCode(discount.getCode());
        response.setDiscountType(discount.getDiscountType().name());
        response.setDiscountValue(discount.getDiscountValue());
        response.setOriginalPrice(request.getOrderTotal());
        response.setDiscountAmount(discountAmount);
        response.setDiscountedPrice(finalPrice);
        response.setMessage("Discount code applied successfully");

        return response;
    }

    /**
     * Validate discount code business rules
     */
    private String validateDiscountCode(DiscountCode discount) {
        LocalDate today = LocalDate.now();

        // Check if active
        if (!discount.getActive()) {
            return "Discount code is inactive";
        }

        // Check if expired
        if (discount.getExpiryDate() != null && today.isAfter(discount.getExpiryDate())) {
            return "Discount code has expired on " + discount.getExpiryDate();
        }

        // Check if started
        if (discount.getStartDate() != null && today.isBefore(discount.getStartDate())) {
            return "Discount code is not yet active. Valid from " + discount.getStartDate();
        }

        // Check usage limit
        if (discount.getUsageLimit() != null &&
            discount.getUsedCount() >= discount.getUsageLimit()) {
            return "Discount code usage limit reached";
        }

        return null; // Valid
    }

    /**
     * Calculate discount amount based on type
     */
    private BigDecimal calculateDiscountAmount(BigDecimal price, DiscountCode.DiscountType type, BigDecimal value) {
        if (type == DiscountCode.DiscountType.percentage) {
            // Percentage discount
            return price.multiply(value)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        } else {
            // Fixed discount
            return value;
        }
    }

    /**
     * Create invalid discount response
     */
    private ValidateDiscountResponse createInvalidResponse(String code, String message) {
        ValidateDiscountResponse response = new ValidateDiscountResponse();
        response.setValid(false);
        response.setCode(code);
        response.setMessage(message);
        return response;
    }

    /**
     * Convert entity to DTO
     */
    private DiscountCodeDTO convertToDTO(DiscountCode discount) {
        return new DiscountCodeDTO(
                discount.getDiscountId(),
                discount.getCode(),
                discount.getDescription(),
                discount.getDiscountType(),
                discount.getDiscountValue(),
                discount.getStartDate(),
                discount.getExpiryDate(),
                discount.getUsageLimit(),
                discount.getUsedCount(),
                discount.getActive()
        );
    }
}

