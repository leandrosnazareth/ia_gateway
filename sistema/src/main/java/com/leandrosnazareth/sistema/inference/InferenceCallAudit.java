package com.leandrosnazareth.sistema.inference;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "inference_call_audit")
public class InferenceCallAudit {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "call_id")
	private Long id;

	@Column(name = "employee_id")
	private Long employeeId;

	@Column(name = "destination_key", nullable = false, length = 64)
	private String destinationKey;

	@Column(name = "model_alias", nullable = false, length = 128)
	private String modelAlias;

	@Column(name = "result", nullable = false, length = 32)
	private String result;

	@Column(name = "duration_ms", nullable = false)
	private long durationMs;

	@Column(name = "queue_wait_ms", nullable = false)
	private long queueWaitMs;

	@Column(name = "correlation_id", nullable = false, length = 64)
	private String correlationId;

	@Column(name = "occurred_at", nullable = false)
	private OffsetDateTime occurredAt;

	protected InferenceCallAudit() {}

	public InferenceCallAudit(Long employeeId, String destinationKey, String modelAlias,
			String result, long durationMs, long queueWaitMs, String correlationId,
			OffsetDateTime occurredAt) {
		this.employeeId = employeeId;
		this.destinationKey = destinationKey;
		this.modelAlias = modelAlias;
		this.result = result;
		this.durationMs = durationMs;
		this.queueWaitMs = queueWaitMs;
		this.correlationId = correlationId;
		this.occurredAt = occurredAt;
	}

	public Long getId() { return id; }
	public Long getEmployeeId() { return employeeId; }
	public String getDestinationKey() { return destinationKey; }
	public String getModelAlias() { return modelAlias; }
	public String getResult() { return result; }
	public long getDurationMs() { return durationMs; }
	public long getQueueWaitMs() { return queueWaitMs; }
	public String getCorrelationId() { return correlationId; }
	public OffsetDateTime getOccurredAt() { return occurredAt; }
}
