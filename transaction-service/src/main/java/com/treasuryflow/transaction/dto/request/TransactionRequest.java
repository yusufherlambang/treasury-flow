package com.treasuryflow.transaction.dto.request;

import com.treasuryflow.transaction.enums.TransactionType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionRequest {

    @NotNull(message = "Transaction type is required")
    private TransactionType transactionType;

    @NotBlank(message = "Buy currency is required")
    @Size(min = 3, max = 3)
    private String buyCurrency;

    @NotBlank(message = "Sell currency is required")
    @Size(min = 3, max = 3)
    private String sellCurrency;

    @NotNull(message = "Buy amount is required")
    @DecimalMin(value = "0.0001")
    private BigDecimal buyAmount;

    @NotNull(message = "Sell amount is required")
    @DecimalMin(value = "0.0001")
    private BigDecimal sellAmount;

    @NotNull(message = "Exchange rate is required")
    @DecimalMin(value = "0.00000001")
    private BigDecimal exchangeRate;

    @NotNull(message = "Value date is required")
    @FutureOrPresent(message = "Value date cannot be in the past")
    private LocalDate valueDate;

    private LocalDate maturityDate;

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public String getBuyCurrency() {
        return buyCurrency;
    }

    public void setBuyCurrency(String buyCurrency) {
        this.buyCurrency = buyCurrency;
    }

    public String getSellCurrency() {
        return sellCurrency;
    }

    public void setSellCurrency(String sellCurrency) {
        this.sellCurrency = sellCurrency;
    }

    public BigDecimal getBuyAmount() {
        return buyAmount;
    }

    public void setBuyAmount(BigDecimal buyAmount) {
        this.buyAmount = buyAmount;
    }

    public BigDecimal getSellAmount() {
        return sellAmount;
    }

    public void setSellAmount(BigDecimal sellAmount) {
        this.sellAmount = sellAmount;
    }

    public BigDecimal getExchangeRate() {
        return exchangeRate;
    }

    public void setExchangeRate(BigDecimal exchangeRate) {
        this.exchangeRate = exchangeRate;
    }

    public LocalDate getValueDate() {
        return valueDate;
    }

    public void setValueDate(LocalDate valueDate) {
        this.valueDate = valueDate;
    }

    public LocalDate getMaturityDate() {
        return maturityDate;
    }

    public void setMaturityDate(LocalDate maturityDate) {
        this.maturityDate = maturityDate;
    }
}
