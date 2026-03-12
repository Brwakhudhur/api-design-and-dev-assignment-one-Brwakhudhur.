package pettopia.api.com.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import pettopia.api.com.dtos.VipMembershipResponseDto;
import pettopia.api.com.service.VipMembershipService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/vip")
@Validated
public class VipMembershipController {

    private final VipMembershipService vipMembershipService;

    public VipMembershipController(VipMembershipService vipMembershipService) {
        this.vipMembershipService = vipMembershipService;
    }

    @PostMapping("/{customerId}")
    public ResponseEntity<VipMembershipResponseDto> upgradeCustomerToVip(@PathVariable Long customerId) {
        VipMembershipResponseDto response = vipMembershipService.upgradeCustomerToVip(customerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<VipMembershipResponseDto> getVipStatus(@PathVariable Long customerId) {
        return ResponseEntity.ok(vipMembershipService.getVipStatus(customerId));
    }

    @PutMapping("/customer/{customerId}/cancel")
    public ResponseEntity<VipMembershipResponseDto> cancelVipMembership(@PathVariable Long customerId) {
        return ResponseEntity.ok(vipMembershipService.cancelVipMembership(customerId));
    }

    @GetMapping
    public ResponseEntity<List<VipMembershipResponseDto>> getAllVipMembers() {
        return ResponseEntity.ok(vipMembershipService.getAllVipMembers());
    }

    @GetMapping("/customer/{customerId}/active")
    public ResponseEntity<Map<String, Object>> isCustomerVip(@PathVariable Long customerId) {
        boolean active = vipMembershipService.isCustomerVip(customerId);
        return ResponseEntity.ok(Map.of(
                "customerId", customerId,
                "isVip", active
        ));
    }
}

