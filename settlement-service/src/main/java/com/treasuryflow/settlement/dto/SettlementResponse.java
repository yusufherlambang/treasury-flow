package com.treasuryflow.settlement.dto.response;

import com.treasuryflow.settlement.enums.SettlementStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class SettlementResponse {

    private String settlementReference;
    private String transactionReference;
    private SettlementStatus settlementStatus;
    private LocalDate settlementDate;
    private String failureReason;
    private LocalDateTime createdAt;

    public SettlementResponse(
            String settlementReference,
            String transactionReference,
            SettlementStatus settlementStatus,
            LocalDate settlementDate,
            String failureReason,
            LocalDateTime createdAt) {

        this.settlementReference = settlementReference;
        this.transactionReference = transactionReference;
        this.settlementStatus = settlementStatus;
        this.settlementDate = settlementDate;
        this.failureReason = failureReason;
        this.createdAt = createdAt;
    }

    public String getSettlementReference() {
        return settlementReference;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public SettlementStatus getSettlementStatus() {
        return settlementStatus;
    }

    public LocalDate getSettlementDate() {
        return settlementDate;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}