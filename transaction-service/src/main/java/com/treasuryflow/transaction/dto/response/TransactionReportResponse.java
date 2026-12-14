package com.treasuryflow.transaction.dto.response;

import java.math.BigDecimal;

public class TransactionReportResponse {

    private String transactionType;
    private String transactionStatus;
    private String buyCurrency;
    private Long totalTransactions;
    private BigDecimal totalBuyAmount;
    private BigDecimal totalSellAmount;
    private String transactionCategory;

    public TransactionReportResponse(
            String transactionType,
            String transactionStatus,
            String buyCurrency,
            Long totalTransactions,
            BigDecimal totalBuyAmount,
            BigDecimal totalSellAmount,
            String transactionCategory) {

        this.transactionType = transactionType;
        this.transactionStatus = transactionStatus;
        this.buyCurrency = buyCurrency;
        this.totalTransactions = totalTransactions;
        this.totalBuyAmount = totalBuyAmount;
        this.totalSellAmount = totalSellAmount;
        this.transactionCategory = transactionCategory;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public String getTransactionStatus() {
        return transactionStatus;
    }

    public String getBuyCurrency() {
        return buyCurrency;
    }

    public Long getTotalTransactions() {
        return totalTransactions;
    }

    public BigDecimal getTotalBuyAmount() {
        return totalBuyAmount;
    }

    public BigDecimal getTotalSellAmount() {
        return totalSellAmount;
    }

    public String getTransactionCategory() {
        return transactionCategory;
    }
}
