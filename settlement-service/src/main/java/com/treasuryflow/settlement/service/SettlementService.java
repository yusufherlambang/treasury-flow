package com.treasuryflow.settlement.service;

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

    public SettlementService(
            SettlementInstructionRepository settlementRepository) {
        this.settlementRepository = settlementRepository;
    }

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