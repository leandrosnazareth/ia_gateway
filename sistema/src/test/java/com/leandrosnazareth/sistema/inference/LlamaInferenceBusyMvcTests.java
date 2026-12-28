package com.leandrosnazareth.sistema.inference;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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

import com.leandrosnazareth.sistema.collaborator.Employee;
import com.leandrosnazareth.sistema.collaborator.EmployeeRepository;
import com.leandrosnazareth.sistema.permissions.EmployeePermission;
import com.leandrosnazareth.sistema.permissions.EmployeePermissionId;
import com.leandrosnazareth.sistema.permissions.EmployeePermissionRepository;
import com.leandrosnazareth.sistema.permissions.LlamaAccessAuthorizationService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Gateway simulado, com limite global 1 e fila 0, para provar a recusa por carga. */
@SpringBootTest(properties = {
	"ia-gateway.inference.max-concurrent=1",
	"ia-gateway.inference.queue-size=0"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(LlamaInferenceBusyMvcTests.CountingGatewayConfig.class)
class LlamaInferenceBusyMvcTests {

	private static final String SECRET_MESSAGE = "mensagem-ficticia-" + UUID.randomUUID();

	static class CountingGateway implements GatewayClient {
		final AtomicInteger calls = new AtomicInteger();

		@Override
		public String complete(String message) {
			calls.incrementAndGet();
			return "resposta ficticia";
		}

		@Override
		public boolean isHealthy() {
			return true;
		}
	}

	@TestConfiguration
	static class CountingGatewayConfig {
		@Bean
		@Primary
		CountingGateway countingGateway() {
			return new CountingGateway();
		}
	}

	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private CountingGateway gateway;
	@Autowired
	private LlamaLoadControl loadControl;
	@Autowired
	private EmployeeRepository employeeRepository;
	@Autowired
	private EmployeePermissionRepository permissionRepository;
	@Autowired
	private InferenceCallAuditRepository auditRepository;

	@BeforeEach
	void reset() {
		gateway.calls.set(0);
	}

	private String allowedEmployee() {
		String subject = "busy-" + UUID.randomUUID();
		Employee employee = employeeRepository.saveAndFlush(
			new Employee(subject, "Colaborador fictício", null, "Departamento de teste", OffsetDateTime.now()));
		permissionRepository.saveAndFlush(new EmployeePermission(
			new EmployeePermissionId(employee.getId(), LlamaAccessAuthorizationService.DESTINATION),
			true, null, OffsetDateTime.now()));
		return subject;
	}

	private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder send(String subject) {
		return post("/api/llama/mensagens")
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"mensagem\":\"" + SECRET_MESSAGE + "\"}")
			.with(SecurityMockMvcRequestPostProcessors.oidcLogin().idToken(token -> token.subject(subject)))
			.with(SecurityMockMvcRequestPostProcessors.csrf());
	}

	@Test
	void busyServerAnswers429WithRetryAfterWithoutCallingGatewayAndRecordsMetadataOnly() throws Exception {
		String subject = allowedEmployee();

		String json;
		try (var occupied = loadControl.acquire(-1L)) {
			json = mockMvc.perform(send(subject))
				.andExpect(status().isTooManyRequests())
				.andExpect(header().exists("Retry-After"))
				.andReturn().getResponse().getContentAsString();
		}

		assertEquals(0, gateway.calls.get(), "Gateway não pode ser chamado quando ocupado");
		String correlation = json.replaceAll(".*\"correlacao\":\"([^\"]+)\".*", "$1");
		List<InferenceCallAudit> rows = auditRepository.findByCorrelationId(correlation);
		assertEquals(1, rows.size());
		assertEquals("BUSY", rows.get(0).getResult());
		assertFalse((rows.get(0).getResult() + rows.get(0).getModelAlias()).contains(SECRET_MESSAGE));
		assertFalse(json.contains(SECRET_MESSAGE));
	}

	@Test
	void afterTheSlotIsFreedTheNextCallPassesAndRecordsWait() throws Exception {
		String subject = allowedEmployee();

		String json = mockMvc.perform(send(subject))
			.andExpect(status().isOk())
			.andReturn().getResponse().getContentAsString();

		assertEquals(1, gateway.calls.get());
		String correlation = json.replaceAll(".*\"correlacao\":\"([^\"]+)\".*", "$1");
		InferenceCallAudit row = auditRepository.findByCorrelationId(correlation).get(0);
		assertEquals("SUCCESS", row.getResult());
		assertEquals(true, row.getQueueWaitMs() >= 0);
	}
}
