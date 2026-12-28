package com.leandrosnazareth.sistema.inference;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Garante que a configuração do LiteLLM do projeto não cria rota alternativa para o Llama local. */
class LiteLlmConfigTest {

	private static final Path CONFIG = Path.of("..", "infra", "litellm", "config.yaml");

	private static List<String> activeLines() throws IOException {
		return Files.readAllLines(CONFIG, StandardCharsets.UTF_8).stream()
			.map(String::strip)
			.filter(line -> !line.isEmpty() && !line.startsWith("#"))
			.toList();
	}

	@Test
	void llamaLocalAliasHasNoFallbackAndNoOtherDestination() throws IOException {
		List<String> lines = activeLines();
		String text = String.join("\n", lines).toLowerCase(Locale.ROOT);

		assertFalse(text.contains("fallback"), "Não pode haver fallback");
		assertFalse(text.contains("router_settings"), "Não pode haver roteamento alternativo");
		for (String provider : List.of("gemini", "vertex", "openai", "anthropic", "azure", "bedrock")) {
			assertFalse(text.contains(provider), "Destino externo não permitido: " + provider);
		}
		assertEquals(1, lines.stream().filter(line -> line.contains("model_name:")).count());
		assertTrue(lines.contains("- model_name: llama-local"));
	}

	@Test
	void endpointAndSecretsComeFromEnvironmentAndMessageLoggingIsOff() throws IOException {
		List<String> lines = activeLines();

		assertTrue(lines.contains("api_base: os.environ/OLLAMA_BASE_URL"));
		assertTrue(lines.contains("master_key: os.environ/LITELLM_MASTER_KEY"));
		assertTrue(lines.contains("turn_off_message_logging: true"));
	}

	@Test
	void composeDoesNotUseLatestTagOrFixedVersionSecret() throws IOException {
		String compose = Files.readString(Path.of("..", "infra", "compose.yaml"), StandardCharsets.UTF_8);

		assertFalse(compose.contains(":latest"));
		assertTrue(compose.contains("${LITELLM_IMAGE_TAG:?"));
	}
}
