package com.treasuryflow.transaction.controller;

import com.treasuryflow.transaction.dto.request.UpdateTransactionStatusRequest;
import com.treasuryflow.transaction.dto.response.TransactionAnalyticsResponse;
import com.treasuryflow.transaction.dto.response.TransactionReportResponse;

import com.treasuryflow.transaction.dto.request.TransactionRequest;
import com.treasuryflow.transaction.dto.response.TransactionResponse;
import com.treasuryflow.transaction.service.TransactionService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> createTransaction(
            @Valid @RequestBody TransactionRequest request) {

        TransactionResponse response =
                transactionService.createTransaction(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{reference}")
    public ResponseEntity<TransactionResponse> getTransactionByReference(
            @PathVariable String reference) {

        TransactionResponse response =
                transactionService.getTransactionByReference(reference);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<TransactionResponse>> getAllTransactions() {

        List<TransactionResponse> response =
                transactionService.getAllTransactions();

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{reference}/status")
    public ResponseEntity<TransactionResponse> updateTransactionStatus(
            @PathVariable String reference,
            @Valid @RequestBody UpdateTransactionStatusRequest request) {

        return ResponseEntity.ok(
                transactionService.updateTransactionStatus(reference, request)
        );
    }

    @GetMapping("/analytics")
    public ResponseEntity<TransactionAnalyticsResponse> getTransactionAnalytics() {

        return ResponseEntity.ok(
                transactionService.getTransactionAnalytics()
        );
    }

    @GetMapping("/report")
    public ResponseEntity<List<TransactionReportResponse>> getTransactionReport(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {

        return ResponseEntity.ok(
                transactionService.getTransactionReport(startDate, endDate)
        );
    }


}
