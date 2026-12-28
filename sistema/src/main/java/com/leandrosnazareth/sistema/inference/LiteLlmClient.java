package com.leandrosnazareth.sistema.inference;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.http.HttpClient;
import java.net.http.HttpTimeoutException;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.leandrosnazareth.sistema.inference.GatewayException.Category;

/**
 * Cliente do LiteLLM. Envia somente o alias configurado no servidor, sem streaming e
 * sem repetição automática.
 */
@Component
public class LiteLlmClient implements GatewayClient {

	private final InferenceProperties properties;
	private final RestClient inferenceClient;
	private final RestClient healthClient;

	public LiteLlmClient(InferenceProperties properties) {
		this.properties = properties;
		if (properties.configured()) {
			this.inferenceClient = build(properties, properties.readTimeout());
			this.healthClient = build(properties, properties.healthTimeout());
		}
		else {
			this.inferenceClient = null;
			this.healthClient = null;
		}
	}

	private static RestClient build(InferenceProperties properties, java.time.Duration readTimeout) {
		HttpClient httpClient = HttpClient.newBuilder()
			.version(HttpClient.Version.HTTP_1_1)
			.connectTimeout(properties.connectTimeout())
			.build();
		JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
		factory.setReadTimeout(readTimeout);
		RestClient.Builder builder = RestClient.builder()
			.baseUrl(properties.baseUrl())
			.requestFactory(factory);
		if (properties.apiKey() != null && !properties.apiKey().isBlank()) {
			builder.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + properties.apiKey());
		}
		return builder.build();
	}

	@Override
	public String complete(String message) {
		if (inferenceClient == null) {
			throw new GatewayException(Category.UNAVAILABLE);
		}
		Map<String, Object> body = Map.of(
			"model", properties.modelAlias(),
			"stream", false,
			"max_tokens", properties.maxResponseTokens(),
			"messages", List.of(Map.of("role", "user", "content", message)));
		try {
			Map<?, ?> response = inferenceClient.post()
				.uri("/v1/chat/completions")
				.contentType(MediaType.APPLICATION_JSON)
				.body(body)
				.retrieve()
				.body(Map.class);
			return extractContent(response);
		}
		catch (GatewayException ex) {
			throw ex;
		}
		catch (RestClientResponseException ex) {
			throw new GatewayException(ex.getStatusCode().is5xxServerError()
				? Category.UNAVAILABLE : Category.REJECTED);
		}
		catch (RestClientException ex) {
			throw new GatewayException(isTimeout(ex) ? Category.TIMEOUT : Category.UNAVAILABLE);
		}
	}

	@Override
	public boolean isHealthy() {
		if (healthClient == null) {
			return false;
		}
		try {
			Map<?, ?> response = healthClient.get()
				.uri(uri -> uri.path("/health").queryParam("model", properties.modelAlias()).build())
				.retrieve()
				.body(Map.class);
			return response != null
				&& response.get("healthy_endpoints") instanceof List<?> healthy
				&& !healthy.isEmpty();
		}
		catch (RuntimeException ex) {
			return false;
		}
	}

	private static String extractContent(Map<?, ?> response) {
		if (response != null && response.get("choices") instanceof List<?> choices
				&& !choices.isEmpty()
				&& choices.get(0) instanceof Map<?, ?> choice
				&& choice.get("message") instanceof Map<?, ?> message
				&& message.get("content") instanceof String content) {
			return content;
		}
		throw new GatewayException(Category.INVALID_RESPONSE);
	}

	private static boolean isTimeout(Throwable error) {
		for (Throwable cause = error; cause != null; cause = cause.getCause()) {
			if (cause instanceof HttpTimeoutException || cause instanceof SocketTimeoutException) {
				return true;
			}
			if (cause.getCause() == cause) {
				break;
			}
		}
		return false;
	}
}
