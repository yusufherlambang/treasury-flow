package com.treasuryflow.transaction.repository;

import com.treasuryflow.transaction.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

import java.util.Optional;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByTransactionReference(
            String transactionReference
    );

    boolean existsByTransactionReference(
            String transactionReference
    );


    @Query(value = """
        WITH transaction_summary AS (
            SELECT
                transaction_type,
                transaction_status,
                buy_currency,
                COUNT(*) AS total_transactions,
                SUM(buy_amount) AS total_buy_amount,
                SUM(sell_amount) AS total_sell_amount
            FROM transactions
            WHERE value_date BETWEEN :startDate AND :endDate
            GROUP BY
                transaction_type,
                transaction_status,
                buy_currency
        )
        SELECT
            transaction_type AS "transactionType",
            transaction_status AS "transactionStatus",
            buy_currency AS "buyCurrency",
            total_transactions AS "totalTransactions",
            total_buy_amount AS "totalBuyAmount",
            total_sell_amount AS "totalSellAmount",
            CASE
                WHEN transaction_status = 'SETTLED' THEN 'COMPLETED'
                WHEN transaction_status = 'FAILED' THEN 'UNSUCCESSFUL'
                WHEN transaction_status = 'PROCESSING' THEN 'IN_PROGRESS'
                ELSE 'WAITING'
            END AS "transactionCategory"
        FROM transaction_summary
        ORDER BY transaction_type, transaction_status, buy_currency
        """, nativeQuery = true)
    List<TransactionReportProjection> getTransactionReport(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

}