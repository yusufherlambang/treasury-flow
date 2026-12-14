package com.treasuryflow.settlement.service;

import com.treasuryflow.settlement.dto.UpdateSettlementStatusRequest;
import com.treasuryflow.settlement.client.TransactionClient;

import com.treasuryflow.settlement.dto.request.SettlementRequest;
import com.treasuryflow.settlement.dto.response.SettlementResponse;
import com.treasuryflow.settlement.entity.SettlementInstruction;
import com.treasuryflow.settlement.enums.SettlementStatus;
import com.treasuryflow.settlement.repository.SettlementInstructionRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class SettlementService {

    private final SettlementInstructionRepository settlementRepository;

    private final TransactionClient transactionClient;

    public SettlementService(
            SettlementInstructionRepository settlementRepository,
            TransactionClient transactionClient) {

        this.settlementRepository = settlementRepository;
        this.transactionClient = transactionClient;
    }

//    private final SettlementInstructionRepository settlementInstructionRepository;
//
//    public SettlementService(
//            SettlementInstructionRepository settlementInstructionRepository) {
//        this.settlementInstructionRepository = settlementInstructionRepository;
//    }

    @Transactional
    public SettlementResponse createSettlement(SettlementRequest request) {

        if (settlementRepository.existsByTransactionReference(
                request.getTransactionReference())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Settlement already exists for transaction: "
                            + request.getTransactionReference()
            );
        }

        SettlementInstruction instruction = SettlementInstruction.create();

        instruction.setSettlementReference(generateSettlementReference());
        instruction.setTransactionReference(request.getTransactionReference());
        instruction.setSettlementStatus(SettlementStatus.PENDING);
        instruction.setSettlementDate(request.getSettlementDate());

        SettlementInstruction saved =
                settlementRepository.save(instruction);

        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public SettlementResponse getSettlementByReference(String reference) {

        SettlementInstruction instruction = settlementRepository
                .findBySettlementReference(reference)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Settlement not found: " + reference
                ));

        return mapToResponse(instruction);
    }

    @Transactional
    public SettlementResponse updateSettlementStatus(
            String settlementReference,
            UpdateSettlementStatusRequest request) {

        SettlementInstruction settlement = settlementRepository
                .findBySettlementReference(settlementReference)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Settlement not found"
                ));

        SettlementStatus newStatus = request.getSettlementStatus();

        if (newStatus == SettlementStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Settlement cannot be changed to PENDING"
            );
        }

        if (settlement.getSettlementStatus() != SettlementStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Settlement has already been processed"
            );
        }

        if (newStatus == SettlementStatus.FAILED
                && (request.getFailureReason() == null
                || request.getFailureReason().isBlank())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Failure reason is required when settlement fails"
            );
        }

        settlement.setSettlementStatus(newStatus);
        settlement.setFailureReason(
                newStatus == SettlementStatus.FAILED
                        ? request.getFailureReason()
                        : null
        );

        SettlementInstruction updated = settlementRepository.save(settlement);

        // Notify Transaction Service
        transactionClient.updateTransactionStatus(
                updated.getTransactionReference(),
                updated.getSettlementStatus()
        );

        return mapToResponse(updated);
    }

    //------------------------------------------------------------

    private String generateSettlementReference() {
        return "STL-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }

    private SettlementResponse mapToResponse(
            SettlementInstruction instruction) {

        return new SettlementResponse(
                instruction.getSettlementReference(),
                instruction.getTransactionReference(),
                instruction.getSettlementStatus(),
                instruction.getSettlementDate(),
                instruction.getFailureReason(),
                instruction.getCreatedAt()
        );
    }
}