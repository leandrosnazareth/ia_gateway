package com.leandrosnazareth.sistema.inference;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.leandrosnazareth.sistema.inference.GatewayException.Category;
import com.sun.net.httpserver.HttpServer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Testes com gateway simulado em loopback. Não provam integração real com o Ollama. */
class LiteLlmClientTest {

	private HttpServer server;
	private final AtomicInteger requests = new AtomicInteger();
	private final List<String> paths = new CopyOnWriteArrayList<>();
	private final List<String> bodies = new CopyOnWriteArrayList<>();
	private volatile int status = 200;
	private volatile String responseBody = "{\"choices\":[{\"message\":{\"content\":\"resposta ficticia\"}}]}";
	private volatile long delayMillis = 0;

	@BeforeEach
	void start() throws IOException {
		server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		server.createContext("/", exchange -> {
			requests.incrementAndGet();
			paths.add(exchange.getRequestURI().toString());
			bodies.add(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
			try {
				Thread.sleep(delayMillis);
			}
			catch (InterruptedException ex) {
				Thread.currentThread().interrupt();
			}
			byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			try {
				exchange.sendResponseHeaders(status, bytes.length);
				try (OutputStream out = exchange.getResponseBody()) {
					out.write(bytes);
				}
			}
			catch (IOException ignored) {
				// o cliente pode ter desistido por tempo limite
			}
		});
		server.start();
	}

	@AfterEach
	void stop() {
		server.stop(0);
	}

	private String baseUrl() {
		return "http://127.0.0.1:" + server.getAddress().getPort();
	}

	private static InferenceProperties properties(String baseUrl, Duration read) {
		return new InferenceProperties(baseUrl, "chave-ficticia", "llama-local",
			Duration.ofSeconds(1), read, Duration.ofSeconds(1), Duration.ofSeconds(30), 4000, 2, 1, 10, Duration.ofSeconds(10), 1024);
	}

	@Test
	void sendsOnlyConfiguredAliasWithoutStreamingAndReturnsContent() {
		LiteLlmClient client = new LiteLlmClient(properties(baseUrl(), Duration.ofSeconds(5)));

		assertEquals("resposta ficticia", client.complete("pergunta ficticia"));

		assertEquals(1, requests.get());
		assertEquals("/v1/chat/completions", paths.get(0));
		String body = bodies.get(0);
		assertTrue(body.contains("\"model\":\"llama-local\""), body);
		assertTrue(body.contains("\"stream\":false"), body);
		assertTrue(body.contains("\"max_tokens\":1024"), body);
	}

	@Test
	void serverErrorBecomesUnavailableAndIsNotRetried() {
		status = 503;
		responseBody = "{\"error\":\"trecho da mensagem ficticia\"}";
		LiteLlmClient client = new LiteLlmClient(properties(baseUrl(), Duration.ofSeconds(5)));

		GatewayException ex = assertThrows(GatewayException.class, () -> client.complete("x"));

		assertEquals(Category.UNAVAILABLE, ex.getCategory());
		assertFalse(String.valueOf(ex.getMessage()).contains("trecho"));
		assertEquals(1, requests.get());
	}

	@Test
	void clientErrorBecomesRejectedAndIsNotRetried() {
		status = 401;
		LiteLlmClient client = new LiteLlmClient(properties(baseUrl(), Duration.ofSeconds(5)));

		assertEquals(Category.REJECTED,
			assertThrows(GatewayException.class, () -> client.complete("x")).getCategory());
		assertEquals(1, requests.get());
	}

	@Test
	void slowGatewayBecomesTimeoutAndIsNotRetried() {
		delayMillis = 1500;
		LiteLlmClient client = new LiteLlmClient(properties(baseUrl(), Duration.ofMillis(300)));

		assertEquals(Category.TIMEOUT,
			assertThrows(GatewayException.class, () -> client.complete("x")).getCategory());
		assertEquals(1, requests.get());
	}

	@Test
	void refusedConnectionBecomesUnavailable() throws IOException {
		int closedPort;
		try (ServerSocket socket = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
			closedPort = socket.getLocalPort();
		}
		LiteLlmClient client = new LiteLlmClient(
			properties("http://127.0.0.1:" + closedPort, Duration.ofSeconds(2)));

		assertEquals(Category.UNAVAILABLE,
			assertThrows(GatewayException.class, () -> client.complete("x")).getCategory());
		assertEquals(0, requests.get());
	}

	@Test
	void malformedResponseBecomesInvalidResponse() {
		responseBody = "{\"choices\":[]}";
		LiteLlmClient client = new LiteLlmClient(properties(baseUrl(), Duration.ofSeconds(5)));

		assertEquals(Category.INVALID_RESPONSE,
			assertThrows(GatewayException.class, () -> client.complete("x")).getCategory());
	}

	@Test
	void unconfiguredClientFailsWithoutAnyNetworkCall() {
		LiteLlmClient client = new LiteLlmClient(properties(null, Duration.ofSeconds(1)));

		assertEquals(Category.UNAVAILABLE,
			assertThrows(GatewayException.class, () -> client.complete("x")).getCategory());
		assertFalse(client.isHealthy());
		assertEquals(0, requests.get());
	}

	@Test
	void healthIsTrueOnlyWhenModelHasHealthyEndpoint() {
		LiteLlmClient client = new LiteLlmClient(properties(baseUrl(), Duration.ofSeconds(5)));

		responseBody = "{\"healthy_endpoints\":[{\"model\":\"x\"}],\"unhealthy_endpoints\":[]}";
		assertTrue(client.isHealthy());
		assertTrue(paths.get(0).startsWith("/health?model=llama-local"), paths.get(0));

		responseBody = "{\"healthy_endpoints\":[],\"unhealthy_endpoints\":[{\"model\":\"x\"}]}";
		assertFalse(client.isHealthy());

		status = 500;
		assertFalse(client.isHealthy());
	}
}
