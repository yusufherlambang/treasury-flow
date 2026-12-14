package com.treasuryflow.transaction.client;

import com.treasuryflow.transaction.client.dto.SettlementResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;

@Component
public class SettlementClient {

    private final RestClient restClient;

    public SettlementClient(
            RestClient.Builder builder,
            @Value("${settlement.service.url:http://localhost:8082}") String settlementServiceUrl) {

        this.restClient = builder
                .baseUrl(settlementServiceUrl)
                .build();
    }

    public SettlementResponse createSettlement(
            String transactionReference,
            LocalDate settlementDate) {

        return restClient.post()
                .uri("/api/v1/settlements")
                .body(new SettlementRequest(
                        transactionReference,
                        settlementDate
                ))
                .retrieve()
                .body(SettlementResponse.class);
    }

    private static class SettlementRequest {

        private final String transactionReference;
        private final LocalDate settlementDate;

        public SettlementRequest(
                String transactionReference,
                LocalDate settlementDate) {
            this.transactionReference = transactionReference;
            this.settlementDate = settlementDate;
        }

        public String getTransactionReference() {
            return transactionReference;
        }

        public LocalDate getSettlementDate() {
            return settlementDate;
        }
    }
}