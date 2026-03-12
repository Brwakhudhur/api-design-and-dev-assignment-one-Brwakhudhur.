package pettopia.api.com.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pettopia.api.com.dtos.StockRiskDto;
import pettopia.api.com.service.StockRiskService;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private StockRiskService stockRiskService;

    @GetMapping(value = "/stock/at-risk", produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<StockRiskDto>> getStockAtRisk() {
        return ResponseEntity.ok(stockRiskService.getStockAtRisk());
    }
}