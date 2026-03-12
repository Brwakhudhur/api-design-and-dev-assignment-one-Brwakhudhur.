package pettopia.api.com.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import pettopia.api.com.dtos.DiscountCodeDTO;
import pettopia.api.com.dtos.ValidateDiscountRequest;
import pettopia.api.com.dtos.ValidateDiscountResponse;
import pettopia.api.com.service.DiscountCodeService;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for discount code operations
 */
@RestController
@RequestMapping("/api/discounts")
@Validated
public class DiscountCodeController {

    @Autowired
    private DiscountCodeService discountService;

    /**
     * Get all discount codes
     * GET /api/discounts
     */
    @GetMapping
    public ResponseEntity<List<DiscountCodeDTO>> getAllDiscounts() {
        List<DiscountCodeDTO> discounts = discountService.getAllDiscounts();
        return ResponseEntity.ok(discounts);
    }

    /**
     * Get discount code by ID
     * GET /api/discounts/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<DiscountCodeDTO> getDiscountById(@PathVariable Integer id) {
        try {
            DiscountCodeDTO discount = discountService.getDiscountById(id);
            return ResponseEntity.ok(discount);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Validate discount code
     * POST /api/discounts/validate
     *
     * Body: { "code": "PETLOVE10", "orderTotal": 100.00 }
     */
    @PostMapping("/validate")
    public ResponseEntity<ValidateDiscountResponse> validateDiscount(
            @Valid @RequestBody ValidateDiscountRequest request) {

        ValidateDiscountResponse response = discountService.validateDiscount(request);

        if (response.getValid()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get discount code by code string
     * GET /api/discounts/code/{code}
     */
    @GetMapping("/code/{code}")
    public ResponseEntity<?> getDiscountByCode(@PathVariable String code) {
        try {
            ValidateDiscountRequest request = new ValidateDiscountRequest();
            request.setCode(code);
            request.setOrderTotal(java.math.BigDecimal.ZERO); // Dummy value for validation

            ValidateDiscountResponse response = discountService.validateDiscount(request);

            if (response.getValid()) {
                return ResponseEntity.ok(Map.of(
                    "code", response.getCode(),
                    "discountType", response.getDiscountType(),
                    "discountValue", response.getDiscountValue(),
                    "message", "Discount code found and active"
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of(
                    "code", code,
                    "message", response.getMessage()
                ));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "code", code,
                "message", "Error retrieving discount code"
            ));
        }
    }
}

