package com.leandrosnazareth.sistema.credits;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Lançamento do razão. Só identificadores, tipo, valor e hora: nunca conteúdo. */
@Entity
@Table(name = "credit_ledger")
public class CreditLedgerEntry {

	public enum Type { RESERVE, SETTLE, RELEASE }

	public enum Reason { NORMAL, UNCERTAIN }

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "entry_id")
	private Long id;

	@Column(name = "wallet_id", nullable = false)
	private Long walletId;

	@Column(name = "correlation_id", nullable = false, length = 64)
	private String correlationId;

	@Column(name = "entry_type", nullable = false, length = 16)
	private String entryType;

	@Column(name = "phase", nullable = false, length = 8)
	private String phase;

	@Column(name = "amount", nullable = false)
	private long amount;

	@Column(name = "reason", nullable = false, length = 16)
	private String reason;

	@Column(name = "occurred_at", nullable = false)
	private OffsetDateTime occurredAt;

	protected CreditLedgerEntry() {}

	public CreditLedgerEntry(Long walletId, String correlationId, Type type, long amount,
			Reason reason, OffsetDateTime occurredAt) {
		this.walletId = walletId;
		this.correlationId = correlationId;
		this.entryType = type.name();
		this.phase = type == Type.RESERVE ? "OPEN" : "CLOSE";
		this.amount = amount;
		this.reason = reason.name();
		this.occurredAt = occurredAt;
	}

	public Long getId() { return id; }
	public Long getWalletId() { return walletId; }
	public String getCorrelationId() { return correlationId; }
	public String getEntryType() { return entryType; }
	public String getPhase() { return phase; }
	public long getAmount() { return amount; }
	public String getReason() { return reason; }
	public OffsetDateTime getOccurredAt() { return occurredAt; }
}
