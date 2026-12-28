package com.leandrosnazareth.sistema.credits;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CreditWalletRepository extends JpaRepository<CreditWallet, Long> {

	Optional<CreditWallet> findByEmployeeIdAndWalletTypeAndPeriodStart(
		Long employeeId, String walletType, LocalDate periodStart);

	/** Reserva atômica: só muda se houver saldo disponível. Devolve 1 se reservou, 0 se não. */
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("update CreditWallet w set w.reserved = w.reserved + :amount "
		+ "where w.id = :id and w.quota - w.consumed - w.reserved >= :amount")
	int reserve(@Param("id") Long id, @Param("amount") long amount);

	/** Reserva vira consumo. Só muda se houver reserva suficiente. */
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("update CreditWallet w set w.reserved = w.reserved - :amount, "
		+ "w.consumed = w.consumed + :amount where w.id = :id and w.reserved >= :amount")
	int settle(@Param("id") Long id, @Param("amount") long amount);

	/** Devolve a reserva ao saldo disponível. Só muda se houver reserva suficiente. */
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("update CreditWallet w set w.reserved = w.reserved - :amount "
		+ "where w.id = :id and w.reserved >= :amount")
	int release(@Param("id") Long id, @Param("amount") long amount);
}
