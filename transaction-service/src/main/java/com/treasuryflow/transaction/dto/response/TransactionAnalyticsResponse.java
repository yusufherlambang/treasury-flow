package com.treasuryflow.transaction.dto.response;

import com.treasuryflow.transaction.enums.TransactionStatus;
import com.treasuryflow.transaction.enums.TransactionType;

import java.math.BigDecimal;
import java.util.Map;

public class TransactionAnalyticsResponse {

    private long totalTransactions;

    private Map<TransactionStatus, Long> countByStatus;

    private Map<TransactionType, Long> countByType;

    private Map<String, BigDecimal> totalBuyAmountByCurrency;

    public TransactionAnalyticsResponse(
            long totalTransactions,
            Map<TransactionStatus, Long> countByStatus,
            Map<TransactionType, Long> countByType,
            Map<String, BigDecimal> totalBuyAmountByCurrency) {

        this.totalTransactions = totalTransactions;
        this.countByStatus = countByStatus;
        this.countByType = countByType;
        this.totalBuyAmountByCurrency = totalBuyAmountByCurrency;
    }

    public long getTotalTransactions() {
        return totalTransactions;
    }

    public Map<TransactionStatus, Long> getCountByStatus() {
        return countByStatus;
    }

    public Map<TransactionType, Long> getCountByType() {
        return countByType;
    }

    public Map<String, BigDecimal> getTotalBuyAmountByCurrency() {
        return totalBuyAmountByCurrency;
    }
}