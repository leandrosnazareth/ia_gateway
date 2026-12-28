package com.leandrosnazareth.sistema.credits;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ActiveProfiles;

import com.leandrosnazareth.sistema.collaborator.Employee;
import com.leandrosnazareth.sistema.collaborator.EmployeeRepository;
import com.leandrosnazareth.sistema.credits.CreditService.InsufficientCreditsException;
import com.leandrosnazareth.sistema.credits.CreditService.Reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Cota 3 e tarifa 1, valores fictícios. Relógio controlado para o teste de mudança de mês. */
@SpringBootTest(properties = {
	"ia-gateway.credits.local-monthly-quota=3",
	"ia-gateway.credits.local-cost-per-send=1"
})
@ActiveProfiles("test")
@Import(CreditServiceTest.ClockConfig.class)
class CreditServiceTest {

	static class MutableClock extends Clock {
		private volatile Instant now = Instant.parse("2026-12-28T12:00:00Z");

		void set(String instant) {
			now = Instant.parse(instant);
		}

		@Override
		public ZoneId getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(ZoneId zone) {
			return this;
		}

		@Override
		public Instant instant() {
			return now;
		}
	}

	@TestConfiguration
	static class ClockConfig {
		@Bean
		@Primary
		MutableClock mutableClock() {
			return new MutableClock();
		}
	}

	@Autowired
	private CreditService credits;
	@Autowired
	private CreditWalletRepository wallets;
	@Autowired
	private CreditLedgerRepository ledger;
	@Autowired
	private EmployeeRepository employees;
	@Autowired
	private MutableClock clock;

	@BeforeEach
	void resetClock() {
		clock.set("2026-12-28T12:00:00Z");
	}

	private Long newEmployee() {
		return employees.saveAndFlush(new Employee("credits-" + UUID.randomUUID(),
			"Colaborador fictício", null, "Departamento de teste", OffsetDateTime.now())).getId();
	}

	private CreditWallet wallet(Long employeeId, String month) {
		return wallets.findByEmployeeIdAndWalletTypeAndPeriodStart(
			employeeId, CreditService.WALLET_TYPE, LocalDate.parse(month)).orElseThrow();
	}

	private static String id() {
		return UUID.randomUUID().toString();
	}

	@Test
	void firstUseOfTheMonthCreatesWalletWithQuotaAndReserves() {
		Long employee = newEmployee();

		credits.reserve(employee, id());

		CreditWallet wallet = wallet(employee, "2026-12-01");
		assertEquals(3, wallet.getQuota());
		assertEquals(1, wallet.getReserved());
		assertEquals(0, wallet.getConsumed());
		assertEquals(2, wallet.getAvailable());
	}

	@Test
	void reserveWithoutBalanceIsRefusedAndBalanceStaysUntouched() {
		Long employee = newEmployee();
		for (int i = 0; i < 3; i++) {
			credits.reserve(employee, id());
		}

		assertThrows(InsufficientCreditsException.class, () -> credits.reserve(employee, id()));

		CreditWallet wallet = wallet(employee, "2026-12-01");
		assertEquals(3, wallet.getReserved());
		assertEquals(0, wallet.getAvailable());
	}

	@Test
	void settleTurnsReservationIntoConsumption() {
		Long employee = newEmployee();
		String correlation = id();
		Reservation reservation = credits.reserve(employee, correlation);

		credits.settle(reservation, false);

		CreditWallet wallet = wallet(employee, "2026-12-01");
		assertEquals(0, wallet.getReserved());
		assertEquals(1, wallet.getConsumed());
		assertEquals(2, ledger.findByCorrelationId(correlation).size());
	}

	@Test
	void releaseGivesTheCreditBack() {
		Long employee = newEmployee();
		Reservation reservation = credits.reserve(employee, id());

		credits.release(reservation);

		CreditWallet wallet = wallet(employee, "2026-12-01");
		assertEquals(0, wallet.getReserved());
		assertEquals(0, wallet.getConsumed());
		assertEquals(3, wallet.getAvailable());
	}

	@Test
	void settlingTwiceChangesTheBalanceOnlyOnce() {
		Long employee = newEmployee();
		String correlation = id();
		Reservation reservation = credits.reserve(employee, correlation);

		credits.settle(reservation, false);
		credits.settle(reservation, false);

		assertEquals(1, wallet(employee, "2026-12-01").getConsumed());
		assertEquals(1, ledger.findByCorrelationId(correlation).stream()
			.filter(entry -> entry.getEntryType().equals("SETTLE")).count());
	}

	@Test
	void releaseAfterSettleAndSettleAfterReleaseAreIgnored() {
		Long employee = newEmployee();
		Reservation settled = credits.reserve(employee, id());
		credits.settle(settled, false);
		credits.release(settled);

		Reservation released = credits.reserve(employee, id());
		credits.release(released);
		credits.settle(released, false);

		CreditWallet wallet = wallet(employee, "2026-12-01");
		assertEquals(1, wallet.getConsumed());
		assertEquals(0, wallet.getReserved());
	}

	@Test
	void releasingTwiceReturnsTheCreditOnlyOnce() {
		Long employee = newEmployee();
		Reservation first = credits.reserve(employee, id());
		credits.reserve(employee, id());

		credits.release(first);
		credits.release(first);

		assertEquals(1, wallet(employee, "2026-12-01").getReserved());
	}

	@Test
	void reservingTheSameCorrelationTwiceReservesOnce() {
		Long employee = newEmployee();
		String correlation = id();

		credits.reserve(employee, correlation);
		credits.reserve(employee, correlation);

		assertEquals(1, wallet(employee, "2026-12-01").getReserved());
	}

	@Test
	void uncertainUseIsSettledAndMarked() {
		Long employee = newEmployee();
		String correlation = id();
		Reservation reservation = credits.reserve(employee, correlation);

		credits.settle(reservation, true);

		assertEquals(1, wallet(employee, "2026-12-01").getConsumed());
		assertTrue(ledger.findByCorrelationId(correlation).stream()
			.anyMatch(entry -> entry.getEntryType().equals("SETTLE") && entry.getReason().equals("UNCERTAIN")));
	}

	@Test
	void newMonthUsesAFreshWalletAndKeepsTheOldOne() {
		Long employee = newEmployee();
		credits.reserve(employee, id());

		clock.set("2027-01-05T12:00:00Z");
		credits.reserve(employee, id());

		assertEquals(1, wallet(employee, "2026-12-01").getReserved());
		CreditWallet january = wallet(employee, "2027-01-01");
		assertEquals(3, january.getQuota());
		assertEquals(1, january.getReserved());
	}

	@Test
	void manyCallsFightingForTheLastCreditsNeverGoNegative() throws Exception {
		Long employee = newEmployee();
		int callers = 12;
		AtomicInteger accepted = new AtomicInteger();
		AtomicInteger refused = new AtomicInteger();
		CountDownLatch start = new CountDownLatch(1);
		ExecutorService pool = Executors.newFixedThreadPool(callers);
		try {
			List<Future<?>> futures = new ArrayList<>();
			for (int i = 0; i < callers; i++) {
				futures.add(pool.submit(() -> {
					start.await();
					try {
						credits.reserve(employee, id());
						accepted.incrementAndGet();
					}
					catch (InsufficientCreditsException ex) {
						refused.incrementAndGet();
					}
					return null;
				}));
			}
			start.countDown();
			for (Future<?> future : futures) {
				future.get(30, TimeUnit.SECONDS);
			}
		}
		finally {
			pool.shutdownNow();
		}

		assertEquals(3, accepted.get(), "Só a cota pode ser reservada");
		assertEquals(callers - 3, refused.get());
		CreditWallet wallet = wallet(employee, "2026-12-01");
		assertEquals(3, wallet.getReserved());
		assertEquals(0, wallet.getAvailable());
		assertEquals(1, wallets.findAll().stream()
			.filter(w -> w.getEmployeeId().equals(employee)).count(), "Uma só carteira por mês");
	}
}
