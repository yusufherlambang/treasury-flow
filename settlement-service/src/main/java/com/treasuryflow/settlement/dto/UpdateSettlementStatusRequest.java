package com.treasuryflow.settlement.dto;

import com.treasuryflow.settlement.enums.SettlementStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UpdateSettlementStatusRequest {

    @NotNull
    private SettlementStatus settlementStatus;

    @Size(max = 500)
    private String failureReason;

    public SettlementStatus getSettlementStatus() {
        return settlementStatus;
    }

    public void setSettlementStatus(SettlementStatus settlementStatus) {
        this.settlementStatus = settlementStatus;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }
}