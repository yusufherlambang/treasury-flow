package com.treasuryflow.settlement.client;

import com.treasuryflow.settlement.enums.SettlementStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class TransactionClient {

    private final RestClient restClient;

    public TransactionClient(
            RestClient.Builder builder,
            @Value("${transaction.service.url:http://localhost:8081}")
            String transactionServiceUrl) {

        this.restClient = builder
                .baseUrl(transactionServiceUrl)
                .build();
    }

    public void updateTransactionStatus(
            String transactionReference,
            SettlementStatus settlementStatus) {

        TransactionStatusRequest request =
                new TransactionStatusRequest(settlementStatus.name());

        restClient.patch()
                .uri("/api/v1/transactions/{reference}/status",
                        transactionReference)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }

    private static class TransactionStatusRequest {

        private final String transactionStatus;

        public TransactionStatusRequest(String transactionStatus) {
            this.transactionStatus = transactionStatus;
        }

        public String getTransactionStatus() {
            return transactionStatus;
        }
    }
}