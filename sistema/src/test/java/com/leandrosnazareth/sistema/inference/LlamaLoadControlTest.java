package com.leandrosnazareth.sistema.inference;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LlamaLoadControlTest {

	private static LlamaLoadControl control(int global, int perEmployee, int queue, Duration wait) {
		return new LlamaLoadControl(new InferenceProperties("http://exemplo.invalido", null,
			"llama-local", Duration.ofSeconds(1), Duration.ofSeconds(1), Duration.ofSeconds(1),
			Duration.ofSeconds(30), 4000, global, perEmployee, queue, wait, 1024));
	}

	@Test
	void callsWithinLimitsPassWithoutWaiting() {
		LlamaLoadControl control = control(2, 1, 0, Duration.ofMillis(50));

		try (var a = control.acquire(1L); var b = control.acquire(2L)) {
			assertEquals(0, a.waitedMs());
			assertTrue(b.waitedMs() < 50);
		}
	}

	@Test
	void employeeAboveOwnLimitIsRefusedWhileOthersStillPass() {
		LlamaLoadControl control = control(3, 1, 0, Duration.ofMillis(50));

		try (var first = control.acquire(1L)) {
			assertThrows(LlamaLoadControl.BusyException.class, () -> control.acquire(1L));
			try (var other = control.acquire(2L)) {
				assertTrue(other.waitedMs() >= 0);
			}
		}
	}

	@Test
	void fullQueueRefusesImmediately() {
		LlamaLoadControl control = control(1, 1, 0, Duration.ofSeconds(5));

		try (var held = control.acquire(1L)) {
			long start = System.nanoTime();
			assertThrows(LlamaLoadControl.BusyException.class, () -> control.acquire(2L));
			assertTrue(Duration.ofNanos(System.nanoTime() - start).toMillis() < 1000,
				"Fila cheia deve recusar na hora");
		}
	}

	@Test
	void waitTimeoutRefusesAndFreesTheQueueSlot() {
		LlamaLoadControl control = control(1, 1, 1, Duration.ofMillis(150));

		try (var held = control.acquire(1L)) {
			LlamaLoadControl.BusyException ex = assertThrows(LlamaLoadControl.BusyException.class,
				() -> control.acquire(2L));
			assertTrue(ex.getWaitedMs() >= 100, "Esperou " + ex.getWaitedMs() + " ms");
			// A fila voltou a ter lugar: a próxima também espera, em vez de recusar na hora.
			assertThrows(LlamaLoadControl.BusyException.class, () -> control.acquire(3L));
		}
		assertEquals(0, control.trackedEmployees());
	}

	@Test
	void queuedCallRunsWhenASlotOpensBeforeTheLimit() throws Exception {
		LlamaLoadControl control = control(1, 1, 2, Duration.ofSeconds(5));
		ExecutorService pool = Executors.newSingleThreadExecutor();
		try {
			var held = control.acquire(1L);
			Future<Long> waiting = pool.submit(() -> {
				try (var permit = control.acquire(2L)) {
					return permit.waitedMs();
				}
			});
			Thread.sleep(200);
			held.close();

			assertTrue(waiting.get(3, TimeUnit.SECONDS) >= 100);
		}
		finally {
			pool.shutdownNow();
		}
	}

	@Test
	void slotIsFreedAfterAnErrorInsideTheTryBlock() {
		LlamaLoadControl control = control(1, 1, 0, Duration.ofMillis(50));

		assertThrows(IllegalStateException.class, () -> {
			try (var permit = control.acquire(1L)) {
				throw new IllegalStateException("falha ficticia");
			}
		});

		try (var again = control.acquire(1L)) {
			assertEquals(1, control.trackedEmployees());
		}
		assertEquals(0, control.trackedEmployees());
	}

	@Test
	void closingTwiceReleasesOnlyOnce() {
		LlamaLoadControl control = control(1, 1, 0, Duration.ofMillis(50));

		var permit = control.acquire(1L);
		permit.close();
		permit.close();

		try (var a = control.acquire(2L)) {
			assertThrows(LlamaLoadControl.BusyException.class, () -> control.acquire(3L));
		}
	}

	@Test
	void concurrentCallsNeverExceedTheGlobalLimit() throws Exception {
		LlamaLoadControl control = control(1, 1, 20, Duration.ofSeconds(10));
		int callers = 8;
		AtomicInteger inside = new AtomicInteger();
		AtomicInteger maxInside = new AtomicInteger();
		CountDownLatch start = new CountDownLatch(1);
		ExecutorService pool = Executors.newFixedThreadPool(callers);
		try {
			java.util.List<Future<?>> futures = new java.util.ArrayList<>();
			for (int i = 0; i < callers; i++) {
				long employee = i;
				futures.add(pool.submit(() -> {
					start.await();
					try (var permit = control.acquire(employee)) {
						int now = inside.incrementAndGet();
						maxInside.accumulateAndGet(now, Math::max);
						Thread.sleep(30);
						inside.decrementAndGet();
					}
					return null;
				}));
			}
			start.countDown();
			for (Future<?> future : futures) {
				future.get(15, TimeUnit.SECONDS);
			}
		}
		finally {
			pool.shutdownNow();
		}

		assertEquals(1, maxInside.get(), "Só uma chamada por vez com limite global 1");
		assertEquals(0, control.trackedEmployees());
	}
}
