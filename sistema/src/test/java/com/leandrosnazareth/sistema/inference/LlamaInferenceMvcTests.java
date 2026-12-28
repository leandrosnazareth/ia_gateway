package com.leandrosnazareth.sistema.inference;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.leandrosnazareth.sistema.collaborator.Employee;
import com.leandrosnazareth.sistema.collaborator.EmployeeRepository;
import com.leandrosnazareth.sistema.permissions.EmployeePermission;
import com.leandrosnazareth.sistema.permissions.EmployeePermissionId;
import com.leandrosnazareth.sistema.permissions.EmployeePermissionRepository;
import com.leandrosnazareth.sistema.permissions.LlamaAccessAuthorizationService;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Usa um gateway simulado com dados fictícios. Não prova integração real com o Ollama. */
@SpringBootTest(properties = "ia-gateway.inference.health-ttl=0s")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(LlamaInferenceMvcTests.FakeGatewayConfig.class)
class LlamaInferenceMvcTests {

	private static final String SECRET_MESSAGE = "mensagem-ficticia-" + UUID.randomUUID();
	private static final String SECRET_REPLY = "resposta-ficticia-" + UUID.randomUUID();

	static class FakeGateway implements GatewayClient {
		final AtomicInteger completeCalls = new AtomicInteger();
		volatile GatewayException.Category failWith;
		volatile boolean healthy;

		@Override
		public String complete(String message) {
			completeCalls.incrementAndGet();
			if (failWith != null) {
				throw new GatewayException(failWith);
			}
			return SECRET_REPLY;
		}

		@Override
		public boolean isHealthy() {
			return healthy;
		}

		void reset() {
			completeCalls.set(0);
			failWith = null;
			healthy = false;
		}
	}

	@TestConfiguration
	static class FakeGatewayConfig {
		@Bean
		@Primary
		FakeGateway fakeGateway() {
			return new FakeGateway();
		}
	}

	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private FakeGateway gateway;
	@Autowired
	private EmployeeRepository employeeRepository;
	@Autowired
	private EmployeePermissionRepository permissionRepository;
	@Autowired
	private InferenceCallAuditRepository auditRepository;

	private ListAppender<ILoggingEvent> logAppender;
	private Logger rootLogger;

	@BeforeEach
	void setUp() {
		gateway.reset();
		rootLogger = (Logger) LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);
		logAppender = new ListAppender<>();
		logAppender.start();
		rootLogger.addAppender(logAppender);
	}

	@AfterEach
	void tearDown() {
		rootLogger.detachAppender(logAppender);
	}

	private String newEmployee(boolean llamaAllowed) {
		String subject = "inference-" + UUID.randomUUID();
		Employee employee = employeeRepository.saveAndFlush(
			new Employee(subject, "Colaborador fictício", null, "Departamento de teste", OffsetDateTime.now()));
		if (llamaAllowed) {
			permissionRepository.saveAndFlush(new EmployeePermission(
				new EmployeePermissionId(employee.getId(), LlamaAccessAuthorizationService.DESTINATION),
				true, null, OffsetDateTime.now()));
		}
		return subject;
	}

	private MockHttpServletRequestBuilder send(String subject, String json, boolean csrf) {
		MockHttpServletRequestBuilder request = post("/api/llama/mensagens")
			.contentType(MediaType.APPLICATION_JSON)
			.content(json)
			.with(SecurityMockMvcRequestPostProcessors.oidcLogin()
				.idToken(token -> token.subject(subject)));
		return csrf ? request.with(SecurityMockMvcRequestPostProcessors.csrf()) : request;
	}

	private static String body(String message) {
		return "{\"mensagem\":\"" + message + "\"}";
	}

	@Test
	void allowedCollaboratorGetsReplyAndOnlyMetadataIsStored() throws Exception {
		String subject = newEmployee(true);

		String json = mockMvc.perform(send(subject, body(SECRET_MESSAGE), true))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString(SECRET_REPLY)))
			.andReturn().getResponse().getContentAsString();

		assertEquals(1, gateway.completeCalls.get());
		String correlation = json.replaceAll(".*\"correlacao\":\"([^\"]+)\".*", "$1");
		List<InferenceCallAudit> rows = auditRepository.findByCorrelationId(correlation);
		assertEquals(1, rows.size());
		InferenceCallAudit row = rows.get(0);
		assertEquals("SUCCESS", row.getResult());
		assertEquals("LLAMA_LOCAL", row.getDestinationKey());
		assertEquals("llama-local", row.getModelAlias());
		String stored = row.getResult() + row.getDestinationKey() + row.getModelAlias();
		assertFalse(stored.contains(SECRET_MESSAGE) || stored.contains(SECRET_REPLY));
		assertNoContentInLogs();
	}

	@Test
	void collaboratorWithoutPermissionIsDeniedAndGatewayIsNotCalled() throws Exception {
		mockMvc.perform(send(newEmployee(false), body(SECRET_MESSAGE), true))
			.andExpect(status().isForbidden());

		assertEquals(0, gateway.completeCalls.get());
	}

	@Test
	void identityWithoutEmployeeRecordIsDeniedAndGatewayIsNotCalled() throws Exception {
		mockMvc.perform(send("sem-registro-" + UUID.randomUUID(), body(SECRET_MESSAGE), true))
			.andExpect(status().isForbidden());

		assertEquals(0, gateway.completeCalls.get());
	}

	@Test
	void requestWithoutCsrfTokenIsRejected() throws Exception {
		mockMvc.perform(send(newEmployee(true), body(SECRET_MESSAGE), false))
			.andExpect(status().isForbidden());

		assertEquals(0, gateway.completeCalls.get());
	}

	@Test
	void unauthenticatedRequestIsRejected() throws Exception {
		mockMvc.perform(post("/api/llama/mensagens")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body(SECRET_MESSAGE))
				.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(status().is3xxRedirection());

		assertEquals(0, gateway.completeCalls.get());
	}

	@Test
	void extraFieldsLikeModelOrUrlAreRejected() throws Exception {
		String subject = newEmployee(true);

		mockMvc.perform(send(subject,
				"{\"mensagem\":\"oi\",\"model\":\"outro\"}", true))
			.andExpect(status().isBadRequest());
		mockMvc.perform(send(subject,
				"{\"mensagem\":\"oi\",\"max_tokens\":99999}", true))
			.andExpect(status().isBadRequest());
		mockMvc.perform(send(subject,
				"{\"mensagem\":\"oi\",\"url\":\"http://exemplo.invalido\"}", true))
			.andExpect(status().isBadRequest());

		assertEquals(0, gateway.completeCalls.get());
	}

	@Test
	void emptyAndTooLongMessagesAreRejectedWithoutCallingGateway() throws Exception {
		String subject = newEmployee(true);

		mockMvc.perform(send(subject, body("   "), true)).andExpect(status().isBadRequest());
		mockMvc.perform(send(subject, "{}", true)).andExpect(status().isBadRequest());
		mockMvc.perform(send(subject, body("a".repeat(4001)), true)).andExpect(status().isBadRequest());

		assertEquals(0, gateway.completeCalls.get());
	}

	@Test
	void gatewayFailuresMapToServiceUnavailableAndTimeoutWithoutExternalCall() throws Exception {
		String subject = newEmployee(true);

		gateway.failWith = GatewayException.Category.UNAVAILABLE;
		mockMvc.perform(send(subject, body(SECRET_MESSAGE), true))
			.andExpect(status().isServiceUnavailable());

		gateway.failWith = GatewayException.Category.TIMEOUT;
		mockMvc.perform(send(subject, body(SECRET_MESSAGE), true))
			.andExpect(status().isGatewayTimeout());

		assertEquals(2, gateway.completeCalls.get(), "Uma chamada por pedido, sem repetição");
		assertNoContentInLogs();
	}

	@Test
	void homeShowsAvailableOnlyWhenGatewayIsHealthy() throws Exception {
		String subject = newEmployee(true);

		gateway.healthy = true;
		mockMvc.perform(get("/").with(SecurityMockMvcRequestPostProcessors.oidcLogin()
				.idToken(token -> token.subject(subject))))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Acesso liberado")))
			.andExpect(content().string(containsString("Integração disponível")));

		gateway.healthy = false;
		mockMvc.perform(get("/").with(SecurityMockMvcRequestPostProcessors.oidcLogin()
				.idToken(token -> token.subject(subject))))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Integração indisponível")))
			.andExpect(content().string(containsString("Ambientes de IA")));
	}

	@Test
	void homeKeepsAccessStateSeparateFromAvailability() throws Exception {
		String subject = newEmployee(false);
		gateway.healthy = true;

		mockMvc.perform(get("/").with(SecurityMockMvcRequestPostProcessors.oidcLogin()
				.idToken(token -> token.subject(subject))))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Acesso não liberado")))
			.andExpect(content().string(containsString("Integração disponível")));
	}

	private void assertNoContentInLogs() {
		for (ILoggingEvent event : logAppender.list) {
			String text = event.getFormattedMessage();
			assertFalse(text.contains(SECRET_MESSAGE), "Mensagem apareceu no log");
			assertFalse(text.contains(SECRET_REPLY), "Resposta apareceu no log");
		}
		assertTrue(logAppender.list.stream()
			.anyMatch(event -> event.getFormattedMessage().contains("inferencia destino=LLAMA_LOCAL")));
	}
}
