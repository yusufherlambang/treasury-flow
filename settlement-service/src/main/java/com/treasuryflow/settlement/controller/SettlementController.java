package com.treasuryflow.settlement.controller;

import com.treasuryflow.settlement.dto.UpdateSettlementStatusRequest;

import com.treasuryflow.settlement.dto.request.SettlementRequest;
import com.treasuryflow.settlement.dto.response.SettlementResponse;
import com.treasuryflow.settlement.service.SettlementService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/settlements")
public class SettlementController {

    private final SettlementService settlementService;

    public SettlementController(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    @PostMapping
    public ResponseEntity<SettlementResponse> createSettlement(
            @Valid @RequestBody SettlementRequest request) {

        SettlementResponse response =
                settlementService.createSettlement(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{reference}")
    public ResponseEntity<SettlementResponse> getSettlementByReference(
            @PathVariable String reference) {

        SettlementResponse response =
                settlementService.getSettlementByReference(reference);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{reference}/status")
    public ResponseEntity<SettlementResponse> updateSettlementStatus(
            @PathVariable String reference,
            @Valid @RequestBody UpdateSettlementStatusRequest request) {

        return ResponseEntity.ok(
                settlementService.updateSettlementStatus(reference, request)
        );
    }
}