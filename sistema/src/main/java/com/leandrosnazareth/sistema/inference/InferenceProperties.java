package com.leandrosnazareth.sistema.inference;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Configuração do gateway de inferência. Endereço e chave vêm do ambiente do servidor,
 * nunca do cliente nem do repositório. Os limites de carga são valores iniciais de
 * desenvolvimento, sem medida real da capacidade do Ollama.
 */
@ConfigurationProperties("ia-gateway.inference")
public record InferenceProperties(
		String baseUrl,
		String apiKey,
		@DefaultValue("llama-local") String modelAlias,
		@DefaultValue("2s") Duration connectTimeout,
		@DefaultValue("60s") Duration readTimeout,
		@DefaultValue("2s") Duration healthTimeout,
		@DefaultValue("30s") Duration healthTtl,
		@DefaultValue("4000") int maxMessageChars,
		@DefaultValue("2") int maxConcurrent,
		@DefaultValue("1") int maxConcurrentPerEmployee,
		@DefaultValue("10") int queueSize,
		@DefaultValue("10s") Duration queueWait,
		@DefaultValue("1024") int maxResponseTokens) {

	public InferenceProperties {
		if (maxConcurrent < 1 || maxConcurrentPerEmployee < 1 || maxResponseTokens < 1
				|| maxMessageChars < 1) {
			throw new IllegalArgumentException("Limites de inferência devem ser positivos");
		}
		if (queueSize < 0 || queueWait == null || queueWait.isNegative()) {
			throw new IllegalArgumentException("Fila de inferência inválida");
		}
	}

	public boolean configured() {
		return baseUrl != null && !baseUrl.isBlank();
	}

	@Override
	public String toString() {
		return "InferenceProperties[configured=" + configured() + ", modelAlias=" + modelAlias + "]";
	}
}
