package com.leandrosnazareth.sistema.inference;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LlamaGatewayHealthTest {

	private static InferenceProperties properties() {
		return new InferenceProperties("http://exemplo.invalido", null, "llama-local",
			Duration.ofSeconds(1), Duration.ofSeconds(1), Duration.ofSeconds(1),
			Duration.ofSeconds(30), 4000, 2, 1, 10, Duration.ofSeconds(10), 1024);
	}

	@Test
	void cachesResultUntilTtlExpires() {
		AtomicInteger calls = new AtomicInteger();
		AtomicLong now = new AtomicLong();
		LlamaGatewayHealth health = new LlamaGatewayHealth(new GatewayClient() {
			public String complete(String message) { throw new UnsupportedOperationException(); }
			public boolean isHealthy() { return calls.incrementAndGet() > 1; }
		}, properties(), now::get);

		assertFalse(health.isAvailable());
		now.set(Duration.ofSeconds(10).toNanos());
		assertFalse(health.isAvailable());
		assertEquals(1, calls.get());

		now.set(Duration.ofSeconds(31).toNanos());
		assertTrue(health.isAvailable());
		assertEquals(2, calls.get());
	}

	@Test
	void unexpectedFailureBecomesUnavailableInsteadOfError() {
		LlamaGatewayHealth health = new LlamaGatewayHealth(new GatewayClient() {
			public String complete(String message) { throw new UnsupportedOperationException(); }
			public boolean isHealthy() { throw new IllegalStateException("falha"); }
		}, properties(), () -> 0L);

		assertFalse(health.isAvailable());
	}
}
