package com.treasuryflow.transaction.dto.response;

import com.treasuryflow.transaction.enums.TransactionStatus;
import com.treasuryflow.transaction.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TransactionResponse {

    private String transactionReference;
    private TransactionType transactionType;
    private String buyCurrency;
    private String sellCurrency;
    private BigDecimal buyAmount;
    private BigDecimal sellAmount;
    private BigDecimal exchangeRate;
    private TransactionStatus transactionStatus;
    private LocalDate valueDate;
    private LocalDate maturityDate;
    private String settlementReference;
    private LocalDateTime createdAt;

    public TransactionResponse(
            String transactionReference,
            TransactionType transactionType,
            String buyCurrency,
            String sellCurrency,
            BigDecimal buyAmount,
            BigDecimal sellAmount,
            BigDecimal exchangeRate,
            TransactionStatus transactionStatus,
            LocalDate valueDate,
            LocalDate maturityDate,
            String settlementReference,
            LocalDateTime createdAt) {

        this.transactionReference = transactionReference;
        this.transactionType = transactionType;
        this.buyCurrency = buyCurrency;
        this.sellCurrency = sellCurrency;
        this.buyAmount = buyAmount;
        this.sellAmount = sellAmount;
        this.exchangeRate = exchangeRate;
        this.transactionStatus = transactionStatus;
        this.valueDate = valueDate;
        this.maturityDate = maturityDate;
        this.settlementReference = settlementReference;
        this.createdAt = createdAt;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public String getBuyCurrency() {
        return buyCurrency;
    }

    public String getSellCurrency() {
        return sellCurrency;
    }

    public BigDecimal getBuyAmount() {
        return buyAmount;
    }

    public BigDecimal getSellAmount() {
        return sellAmount;
    }

    public BigDecimal getExchangeRate() {
        return exchangeRate;
    }

    public TransactionStatus getTransactionStatus() {
        return transactionStatus;
    }

    public LocalDate getValueDate() {
        return valueDate;
    }

    public LocalDate getMaturityDate() {
        return maturityDate;
    }

    public String getSettlementReference() {
        return settlementReference;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
