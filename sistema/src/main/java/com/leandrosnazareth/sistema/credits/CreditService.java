package com.leandrosnazareth.sistema.credits;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import com.leandrosnazareth.sistema.credits.CreditLedgerEntry.Reason;
import com.leandrosnazareth.sistema.credits.CreditLedgerEntry.Type;

/**
 * Créditos do Llama local: reservar antes da chamada, liquidar ou liberar depois.
 * Cada operação é uma transação curta e nunca fica aberta durante a chamada ao gateway.
 * O razão é a prova de que uma operação já aconteceu: o lançamento é gravado antes de
 * mexer no saldo, e a restrição única impede repetir ou fechar a mesma chamada duas vezes.
 */
@Service
public class CreditService {

	public static final String WALLET_TYPE = "LOCAL";

	/** Reserva ativa de uma chamada. */
	public record Reservation(Long walletId, String correlation, long amount) {}

	public static class InsufficientCreditsException extends RuntimeException {
		public InsufficientCreditsException() {
			super("CREDITS_EXHAUSTED", null, false, false);
		}
	}

	private final CreditWalletRepository wallets;
	private final CreditLedgerRepository ledger;
	private final CreditProperties properties;
	private final TransactionTemplate transaction;
	private final Clock clock;

	public CreditService(CreditWalletRepository wallets, CreditLedgerRepository ledger,
			CreditProperties properties, TransactionTemplate transaction, Clock clock) {
		this.wallets = wallets;
		this.ledger = ledger;
		this.properties = properties;
		this.transaction = transaction;
		this.clock = clock;
	}

	/** Reserva o custo do envio. Falha sem saldo. Repetir a mesma correlação não reserva de novo. */
	public Reservation reserve(Long employeeId, String correlation) {
		long amount = properties.localCostPerSend();
		CreditWallet wallet = currentWallet(employeeId);
		Boolean reserved = transaction.execute(status -> {
			if (hasEntry(wallet.getId(), correlation, Type.RESERVE)) {
				return true;
			}
			if (wallets.reserve(wallet.getId(), amount) == 0) {
				return false;
			}
			ledger.saveAndFlush(new CreditLedgerEntry(wallet.getId(), correlation, Type.RESERVE,
				amount, Reason.NORMAL, OffsetDateTime.now(clock)));
			return true;
		});
		if (!Boolean.TRUE.equals(reserved)) {
			throw new InsufficientCreditsException();
		}
		return new Reservation(wallet.getId(), correlation, amount);
	}

	/** Reserva vira consumo. Com {@code uncertain}, o lançamento fica marcado "uso incerto". */
	public void settle(Reservation reservation, boolean uncertain) {
		close(reservation, Type.SETTLE, uncertain ? Reason.UNCERTAIN : Reason.NORMAL);
	}

	/** Devolve a reserva ao saldo. Ignorado se a chamada já foi fechada. */
	public void release(Reservation reservation) {
		close(reservation, Type.RELEASE, Reason.NORMAL);
	}

	private void close(Reservation reservation, Type type, Reason reason) {
		try {
			transaction.executeWithoutResult(status -> {
				if (!hasEntry(reservation.walletId(), reservation.correlation(), Type.RESERVE)
						|| hasEntry(reservation.walletId(), reservation.correlation(), Type.SETTLE)
						|| hasEntry(reservation.walletId(), reservation.correlation(), Type.RELEASE)) {
					return;
				}
				// O lançamento vem primeiro: se outra operação fechou a chamada ao mesmo tempo,
				// a restrição única falha aqui e a transação inteira volta atrás.
				ledger.saveAndFlush(new CreditLedgerEntry(reservation.walletId(),
					reservation.correlation(), type, reservation.amount(), reason,
					OffsetDateTime.now(clock)));
				int changed = type == Type.SETTLE
					? wallets.settle(reservation.walletId(), reservation.amount())
					: wallets.release(reservation.walletId(), reservation.amount());
				if (changed != 1) {
					throw new IllegalStateException("Saldo reservado inconsistente");
				}
			});
		}
		catch (DataIntegrityViolationException alreadyClosed) {
			// Outra operação já fechou esta chamada. O saldo não muda de novo.
		}
	}

	private boolean hasEntry(Long walletId, String correlation, Type type) {
		List<CreditLedgerEntry> entries = ledger.findByWalletIdAndCorrelationId(walletId, correlation);
		return entries.stream().anyMatch(entry -> entry.getEntryType().equals(type.name()));
	}

	private CreditWallet currentWallet(Long employeeId) {
		LocalDate period = LocalDate.now(clock).withDayOfMonth(1);
		return wallets.findByEmployeeIdAndWalletTypeAndPeriodStart(employeeId, WALLET_TYPE, period)
			.orElseGet(() -> {
				try {
					return wallets.saveAndFlush(new CreditWallet(employeeId, WALLET_TYPE, period,
						properties.localMonthlyQuota()));
				}
				catch (DataIntegrityViolationException raced) {
					return wallets.findByEmployeeIdAndWalletTypeAndPeriodStart(
						employeeId, WALLET_TYPE, period).orElseThrow(() -> raced);
				}
			});
	}
}
