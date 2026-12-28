package com.leandrosnazareth.sistema.inference;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Component;

/**
 * Controle de carga do Llama local, em memória. Limita chamadas simultâneas (global e por
 * colaborador) e mantém uma fila curta. Fila cheia ou espera esgotada recusam a chamada.
 * Com mais de um servidor, cada um limita sozinho.
 */
@Component
public class LlamaLoadControl {

	/** Recusa por carga. Guarda só o tempo esperado. */
	public static class BusyException extends RuntimeException {
		private final long waitedMs;

		BusyException(long waitedMs) {
			super("BUSY", null, false, false);
			this.waitedMs = waitedMs;
		}

		public long getWaitedMs() {
			return waitedMs;
		}
	}

	/** Vaga em uso. Fechar libera as duas vagas; fechar de novo não faz nada. */
	public final class Permit implements AutoCloseable {
		private final long waitedMs;
		private final EmployeeSlot slot;
		private final Long employeeId;
		private final AtomicBoolean closed = new AtomicBoolean();

		private Permit(long waitedMs, Long employeeId, EmployeeSlot slot) {
			this.waitedMs = waitedMs;
			this.employeeId = employeeId;
			this.slot = slot;
		}

		public long waitedMs() {
			return waitedMs;
		}

		@Override
		public void close() {
			if (closed.compareAndSet(false, true)) {
				global.release();
				slot.semaphore.release();
				leave(employeeId);
			}
		}
	}

	private static final class EmployeeSlot {
		private final Semaphore semaphore;
		private int users;

		private EmployeeSlot(int permits) {
			this.semaphore = new Semaphore(permits, true);
		}
	}

	private final InferenceProperties properties;
	private final Semaphore global;
	private final ConcurrentHashMap<Long, EmployeeSlot> slots = new ConcurrentHashMap<>();
	private final AtomicInteger waiting = new AtomicInteger();

	public LlamaLoadControl(InferenceProperties properties) {
		this.properties = properties;
		this.global = new Semaphore(properties.maxConcurrent(), true);
	}

	public Permit acquire(Long employeeId) {
		long start = System.nanoTime();
		EmployeeSlot slot = enter(employeeId);
		boolean employeeHeld = false;
		boolean globalHeld = false;
		boolean counted = false;
		boolean success = false;
		try {
			employeeHeld = slot.semaphore.tryAcquire();
			if (employeeHeld) {
				globalHeld = global.tryAcquire();
			}
			if (!(employeeHeld && globalHeld)) {
				if (waiting.incrementAndGet() > properties.queueSize()) {
					waiting.decrementAndGet();
					throw new BusyException(elapsedMs(start));
				}
				counted = true;
				long deadline = start + properties.queueWait().toNanos();
				if (!employeeHeld) {
					employeeHeld = slot.semaphore.tryAcquire(remaining(deadline), TimeUnit.NANOSECONDS);
				}
				if (employeeHeld && !globalHeld) {
					globalHeld = global.tryAcquire(remaining(deadline), TimeUnit.NANOSECONDS);
				}
				if (!(employeeHeld && globalHeld)) {
					throw new BusyException(elapsedMs(start));
				}
			}
			success = true;
			return new Permit(elapsedMs(start), employeeId, slot);
		}
		catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			throw new BusyException(elapsedMs(start));
		}
		finally {
			if (counted) {
				waiting.decrementAndGet();
			}
			if (!success) {
				if (globalHeld) {
					global.release();
				}
				if (employeeHeld) {
					slot.semaphore.release();
				}
				leave(employeeId);
			}
		}
	}

	/** Quantos colaboradores têm vaga ou espera no momento. Útil para testes de limpeza. */
	int trackedEmployees() {
		return slots.size();
	}

	private EmployeeSlot enter(Long employeeId) {
		return slots.compute(employeeId, (id, current) -> {
			EmployeeSlot slot = current != null ? current
				: new EmployeeSlot(properties.maxConcurrentPerEmployee());
			slot.users++;
			return slot;
		});
	}

	private void leave(Long employeeId) {
		slots.compute(employeeId, (id, current) -> {
			if (current == null) {
				return null;
			}
			current.users--;
			return current.users <= 0 ? null : current;
		});
	}

	private static long remaining(long deadlineNanos) {
		return Math.max(0L, deadlineNanos - System.nanoTime());
	}

	private static long elapsedMs(long startNanos) {
		return (System.nanoTime() - startNanos) / 1_000_000L;
	}
}
