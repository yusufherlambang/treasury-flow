package com.treasuryflow.transaction.repository;

import java.math.BigDecimal;

public interface TransactionReportProjection {

    String getTransactionType();

    String getTransactionStatus();

    String getBuyCurrency();

    Long getTotalTransactions();

    BigDecimal getTotalBuyAmount();

    BigDecimal getTotalSellAmount();

    String getTransactionCategory();
}
