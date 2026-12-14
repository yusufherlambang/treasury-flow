package com.treasuryflow.transaction.service;

import com.treasuryflow.transaction.client.SettlementClient;
import com.treasuryflow.transaction.client.dto.SettlementResponse;

import com.treasuryflow.transaction.dto.request.UpdateTransactionStatusRequest;
import com.treasuryflow.transaction.dto.response.TransactionAnalyticsResponse;

import com.treasuryflow.transaction.dto.response.TransactionReportResponse;
import com.treasuryflow.transaction.repository.TransactionReportProjection;

import com.treasuryflow.transaction.dto.request.TransactionRequest;
import com.treasuryflow.transaction.dto.response.TransactionResponse;
import com.treasuryflow.transaction.entity.Transaction;
import com.treasuryflow.transaction.enums.TransactionStatus;
import com.treasuryflow.transaction.enums.TransactionType;
import com.treasuryflow.transaction.repository.TransactionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

import java.time.LocalDate;
import java.util.UUID;

import java.util.Map;
import java.math.BigDecimal;


@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    //restClient
    private final SettlementClient settlementClient;

    public TransactionService(
            TransactionRepository transactionRepository,
            SettlementClient settlementClient) {

        this.transactionRepository = transactionRepository;
        this.settlementClient = settlementClient;
    }

    @Transactional
    public TransactionResponse createTransaction(
            TransactionRequest request) {

        validateTransaction(request);

        Transaction transaction = Transaction.create();

        transaction.setTransactionReference(
                generateTransactionReference()
        );

        transaction.setTransactionType(request.getTransactionType());
        transaction.setBuyCurrency(
                request.getBuyCurrency().toUpperCase()
        );
        transaction.setSellCurrency(
                request.getSellCurrency().toUpperCase()
        );
        transaction.setBuyAmount(request.getBuyAmount());
        transaction.setSellAmount(request.getSellAmount());
        transaction.setExchangeRate(request.getExchangeRate());
        transaction.setValueDate(request.getValueDate());
        transaction.setMaturityDate(request.getMaturityDate());
        transaction.setTransactionStatus(TransactionStatus.PENDING);

        Transaction savedTransaction =
                transactionRepository.save(transaction);

        //restClient
        SettlementResponse settlementResponse =
                settlementClient.createSettlement(
                        savedTransaction.getTransactionReference(),
                        savedTransaction.getValueDate()
                );

        savedTransaction.setSettlementReference(
                settlementResponse.getSettlementReference()
        );

        savedTransaction.setTransactionStatus(TransactionStatus.PROCESSING);

        savedTransaction = transactionRepository.save(savedTransaction);

        return mapToResponse(savedTransaction);
    }

    @Transactional(readOnly = true)
    public TransactionResponse getTransactionByReference(String reference) {

        Transaction transaction = transactionRepository
                .findByTransactionReference(reference)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Transaction not found: " + reference
                ));

        return mapToResponse(transaction);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getAllTransactions() {

        return transactionRepository
                .findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public TransactionResponse updateTransactionStatus(
            String transactionReference,
            UpdateTransactionStatusRequest request) {

        Transaction transaction = transactionRepository
                .findByTransactionReference(transactionReference)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Transaction not found"
                ));

        TransactionStatus newStatus = request.getTransactionStatus();

        if (newStatus != TransactionStatus.SETTLED
                && newStatus != TransactionStatus.FAILED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transaction status must be SETTLED or FAILED"
            );
        }

        if (transaction.getTransactionStatus() != TransactionStatus.PROCESSING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only PROCESSING transactions can be updated"
            );
        }

        transaction.setTransactionStatus(newStatus);

        Transaction updated = transactionRepository.save(transaction);

        return mapToResponse(updated);
    }

    @Transactional(readOnly = true)
    public TransactionAnalyticsResponse getTransactionAnalytics() {

        List<Transaction> transactions = transactionRepository.findAll();

        Map<TransactionStatus, Long> countByStatus =
                transactions.stream()
                        .collect(Collectors.groupingBy(
                                Transaction::getTransactionStatus,
                                Collectors.counting()
                        ));

        Map<TransactionType, Long> countByType =
                transactions.stream()
                        .collect(Collectors.groupingBy(
                                Transaction::getTransactionType,
                                Collectors.counting()
                        ));

        Map<String, BigDecimal> totalBuyAmountByCurrency =
                transactions.stream()
                        .collect(Collectors.groupingBy(
                                Transaction::getBuyCurrency,
                                Collectors.reducing(
                                        BigDecimal.ZERO,
                                        Transaction::getBuyAmount,
                                        BigDecimal::add
                                )
                        ));

        return new TransactionAnalyticsResponse(
                transactions.size(),
                countByStatus,
                countByType,
                totalBuyAmountByCurrency
        );
    }

    @Transactional(readOnly = true)
    public List<TransactionReportResponse> getTransactionReport(
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date are required");
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date must not be after end date"
            );
        }

        List<TransactionReportProjection> reports =
                transactionRepository.getTransactionReport(startDate, endDate);

        return reports.stream()
                .map(report -> new TransactionReportResponse(
                        report.getTransactionType(),
                        report.getTransactionStatus(),
                        report.getBuyCurrency(),
                        report.getTotalTransactions(),
                        report.getTotalBuyAmount(),
                        report.getTotalSellAmount(),
                        report.getTransactionCategory()
                ))
                .toList();
    }


    //---------------------------------------------------

    private void validateTransaction(TransactionRequest request) {

        if (request.getBuyCurrency().equalsIgnoreCase(
                request.getSellCurrency())) {
            throw new IllegalArgumentException(
                    "Buy currency and sell currency must be different"
            );
        }

        if (request.getTransactionType() == TransactionType.FX_SPOT
                && request.getMaturityDate() != null) {
            throw new IllegalArgumentException(
                    "FX Spot must not have maturity date"
            );
        }

        if (request.getTransactionType() == TransactionType.FX_FORWARD) {

            if (request.getMaturityDate() == null) {
                throw new IllegalArgumentException(
                        "FX Forward requires maturity date"
                );
            }

            if (!request.getMaturityDate().isAfter(
                    request.getValueDate())) {
                throw new IllegalArgumentException(
                        "Maturity date must be after value date"
                );
            }
        }
    }

    private String generateTransactionReference() {
        return "TRX-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }

    private TransactionResponse mapToResponse(
            Transaction transaction) {

        return new TransactionResponse(
                transaction.getTransactionReference(),
                transaction.getTransactionType(),
                transaction.getBuyCurrency(),
                transaction.getSellCurrency(),
                transaction.getBuyAmount(),
                transaction.getSellAmount(),
                transaction.getExchangeRate(),
                transaction.getTransactionStatus(),
                transaction.getValueDate(),
                transaction.getMaturityDate(),
                transaction.getSettlementReference(),
                transaction.getCreatedAt()
        );
    }
}
