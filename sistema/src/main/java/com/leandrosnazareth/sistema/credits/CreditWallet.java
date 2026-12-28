package com.leandrosnazareth.sistema.credits;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Carteira mensal de créditos. Valores inteiros. As mudanças de saldo acontecem só por
 * atualizações condicionais no repositório, nunca por setters.
 */
@Entity
@Table(name = "credit_wallet")
public class CreditWallet {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "wallet_id")
	private Long id;

	@Column(name = "employee_id", nullable = false)
	private Long employeeId;

	@Column(name = "wallet_type", nullable = false, length = 32)
	private String walletType;

	@Column(name = "period_start", nullable = false)
	private LocalDate periodStart;

	@Column(name = "quota", nullable = false)
	private long quota;

	@Column(name = "consumed", nullable = false)
	private long consumed;

	@Column(name = "reserved", nullable = false)
	private long reserved;

	protected CreditWallet() {}

	public CreditWallet(Long employeeId, String walletType, LocalDate periodStart, long quota) {
		this.employeeId = employeeId;
		this.walletType = walletType;
		this.periodStart = periodStart;
		this.quota = quota;
	}

	public Long getId() { return id; }
	public Long getEmployeeId() { return employeeId; }
	public String getWalletType() { return walletType; }
	public LocalDate getPeriodStart() { return periodStart; }
	public long getQuota() { return quota; }
	public long getConsumed() { return consumed; }
	public long getReserved() { return reserved; }
	public long getAvailable() { return quota - consumed - reserved; }
}
