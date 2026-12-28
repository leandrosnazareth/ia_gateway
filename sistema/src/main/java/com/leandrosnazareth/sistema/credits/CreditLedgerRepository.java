package com.leandrosnazareth.sistema.credits;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CreditLedgerRepository extends JpaRepository<CreditLedgerEntry, Long> {

	List<CreditLedgerEntry> findByWalletIdAndCorrelationId(Long walletId, String correlationId);

	List<CreditLedgerEntry> findByCorrelationId(String correlationId);
}
