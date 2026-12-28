package com.leandrosnazareth.sistema.inference;

import java.util.function.LongSupplier;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/** Saúde do gateway com cache curto. Nunca lança erro para quem consulta. */
@Component
public class LlamaGatewayHealth {

	private final GatewayClient gatewayClient;
	private final long ttlNanos;
	private final LongSupplier nanoClock;

	private boolean lastValue;
	private long lastCheckedAt;
	private boolean checked;

	@Autowired
	public LlamaGatewayHealth(GatewayClient gatewayClient, InferenceProperties properties) {
		this(gatewayClient, properties, System::nanoTime);
	}

	LlamaGatewayHealth(GatewayClient gatewayClient, InferenceProperties properties,
			LongSupplier nanoClock) {
		this.gatewayClient = gatewayClient;
		this.ttlNanos = properties.healthTtl().toNanos();
		this.nanoClock = nanoClock;
	}

	public synchronized boolean isAvailable() {
		long now = nanoClock.getAsLong();
		if (!checked || now - lastCheckedAt >= ttlNanos) {
			boolean value;
			try {
				value = gatewayClient.isHealthy();
			}
			catch (RuntimeException ex) {
				value = false;
			}
			lastValue = value;
			lastCheckedAt = now;
			checked = true;
		}
		return lastValue;
	}
}
