package com.leandrosnazareth.sistema.inference;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Configuração do gateway de inferência. Endereço e chave vêm do ambiente do servidor,
 * nunca do cliente nem do repositório.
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
		@DefaultValue("4000") int maxMessageChars) {

	public boolean configured() {
		return baseUrl != null && !baseUrl.isBlank();
	}

	@Override
	public String toString() {
		return "InferenceProperties[configured=" + configured() + ", modelAlias=" + modelAlias + "]";
	}
}
