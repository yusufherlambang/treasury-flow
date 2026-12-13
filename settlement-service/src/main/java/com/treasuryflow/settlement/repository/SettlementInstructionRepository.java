package com.treasuryflow.settlement.repository;

import com.treasuryflow.settlement.entity.SettlementInstruction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SettlementInstructionRepository
        extends JpaRepository<SettlementInstruction, Long> {

    Optional<SettlementInstruction> findBySettlementReference(
            String settlementReference
    );

    Optional<SettlementInstruction> findByTransactionReference(
            String transactionReference
    );

    boolean existsByTransactionReference(
            String transactionReference
    );
}