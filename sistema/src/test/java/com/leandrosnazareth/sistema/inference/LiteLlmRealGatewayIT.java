package com.leandrosnazareth.sistema.inference;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Teste contra o LiteLLM e o Ollama reais. Desligado por padrão: só roda quando
 * IA_GATEWAY_REAL_URL está definida. Usa somente texto fictício.
 * Depende do servidor do Ollama, do modelo instalado, da rota de rede e da chave
 * (IA_GATEWAY_REAL_KEY). Não roda no {@code mvn test} comum.
 */
@EnabledIfEnvironmentVariable(named = "IA_GATEWAY_REAL_URL", matches = ".+")
class LiteLlmRealGatewayIT {

	@Test
	void realGatewayIsHealthyAndAnswersAFictionalMessage() {
		InferenceProperties properties = new InferenceProperties(
			System.getenv("IA_GATEWAY_REAL_URL"), System.getenv("IA_GATEWAY_REAL_KEY"),
			"llama-local", Duration.ofSeconds(3), Duration.ofSeconds(120), Duration.ofSeconds(5),
			Duration.ofSeconds(30), 4000, 2, 1, 10, Duration.ofSeconds(10), 1024);
		LiteLlmClient client = new LiteLlmClient(properties);

		assertTrue(client.isHealthy());
		assertFalse(client.complete("Responda apenas: ok").isBlank());
	}
}
