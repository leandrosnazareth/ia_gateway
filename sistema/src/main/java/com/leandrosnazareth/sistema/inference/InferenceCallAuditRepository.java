package com.leandrosnazareth.sistema.inference;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InferenceCallAuditRepository extends JpaRepository<InferenceCallAudit, Long> {

	List<InferenceCallAudit> findByCorrelationId(String correlationId);
}
