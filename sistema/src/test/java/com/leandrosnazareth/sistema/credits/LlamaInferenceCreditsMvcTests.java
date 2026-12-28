package com.leandrosnazareth.sistema.credits;

import java.time.LocalDate;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.leandrosnazareth.sistema.collaborator.Employee;
import com.leandrosnazareth.sistema.collaborator.EmployeeRepository;
import com.leandrosnazareth.sistema.inference.GatewayClient;
import com.leandrosnazareth.sistema.inference.GatewayException;
import com.leandrosnazareth.sistema.permissions.EmployeePermission;
import com.leandrosnazareth.sistema.permissions.EmployeePermissionId;
import com.leandrosnazareth.sistema.permissions.EmployeePermissionRepository;
import com.leandrosnazareth.sistema.permissions.LlamaAccessAuthorizationService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Cota 2 e gateway simulado. Dados fictícios; não prova integração real. */
@SpringBootTest(properties = {
	"ia-gateway.credits.local-monthly-quota=2",
	"ia-gateway.credits.local-cost-per-send=1"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(LlamaInferenceCreditsMvcTests.FakeGatewayConfig.class)
class LlamaInferenceCreditsMvcTests {

	private static final String SECRET_MESSAGE = "mensagem-ficticia-" + UUID.randomUUID();

	static class FakeGateway implements GatewayClient {
		final AtomicInteger calls = new AtomicInteger();
		volatile GatewayException.Category failWith;

		@Override
		public String complete(String message) {
			calls.incrementAndGet();
			if (failWith != null) {
				throw new GatewayException(failWith);
			}
			return "resposta ficticia";
		}

		@Override
		public boolean isHealthy() {
			return true;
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
	private CreditWalletRepository wallets;
	@Autowired
	private CreditLedgerRepository ledger;

	@BeforeEach
	void reset() {
		gateway.calls.set(0);
		gateway.failWith = null;
	}

	private record Collaborator(String subject, Long id) {}

	private Collaborator allowedCollaborator() {
		String subject = "credits-mvc-" + UUID.randomUUID();
		Employee employee = employeeRepository.saveAndFlush(
			new Employee(subject, "Colaborador fictício", null, "Departamento de teste", OffsetDateTime.now()));
		permissionRepository.saveAndFlush(new EmployeePermission(
			new EmployeePermissionId(employee.getId(), LlamaAccessAuthorizationService.DESTINATION),
			true, null, OffsetDateTime.now()));
		return new Collaborator(subject, employee.getId());
	}

	private MockHttpServletRequestBuilder send(Collaborator collaborator, String json) {
		return post("/api/llama/mensagens")
			.contentType(MediaType.APPLICATION_JSON)
			.content(json)
			.with(SecurityMockMvcRequestPostProcessors.oidcLogin()
				.idToken(token -> token.subject(collaborator.subject())))
			.with(SecurityMockMvcRequestPostProcessors.csrf());
	}

	private static String body() {
		return "{\"mensagem\":\"" + SECRET_MESSAGE + "\"}";
	}

	private java.util.Optional<CreditWallet> wallet(Collaborator collaborator) {
		return wallets.findByEmployeeIdAndWalletTypeAndPeriodStart(collaborator.id(),
			CreditService.WALLET_TYPE, LocalDate.now().withDayOfMonth(1));
	}

	@Test
	void successfulCallConsumesTheTariff() throws Exception {
		Collaborator collaborator = allowedCollaborator();

		mockMvc.perform(send(collaborator, body())).andExpect(status().isOk());

		CreditWallet wallet = wallet(collaborator).orElseThrow();
		assertEquals(1, wallet.getConsumed());
		assertEquals(0, wallet.getReserved());
	}

	@Test
	void callWithoutBalanceAnswers402AndDoesNotCallTheGateway() throws Exception {
		Collaborator collaborator = allowedCollaborator();
		mockMvc.perform(send(collaborator, body())).andExpect(status().isOk());
		mockMvc.perform(send(collaborator, body())).andExpect(status().isOk());
		assertEquals(2, gateway.calls.get());

		mockMvc.perform(send(collaborator, body())).andExpect(status().isPaymentRequired());

		assertEquals(2, gateway.calls.get(), "Gateway não pode ser chamado sem saldo");
		assertEquals(2, wallet(collaborator).orElseThrow().getConsumed());
	}

	@Test
	void failureWithoutUseGivesTheCreditBack() throws Exception {
		Collaborator collaborator = allowedCollaborator();
		gateway.failWith = GatewayException.Category.UNAVAILABLE;

		mockMvc.perform(send(collaborator, body())).andExpect(status().isServiceUnavailable());

		CreditWallet wallet = wallet(collaborator).orElseThrow();
		assertEquals(0, wallet.getConsumed());
		assertEquals(0, wallet.getReserved());
		assertEquals(2, wallet.getAvailable());
	}

	@Test
	void timeoutIsChargedAndMarkedUncertainWithoutRetry() throws Exception {
		Collaborator collaborator = allowedCollaborator();
		gateway.failWith = GatewayException.Category.TIMEOUT;

		mockMvc.perform(send(collaborator, body())).andExpect(status().isGatewayTimeout());

		assertEquals(1, gateway.calls.get(), "Sem repetição automática");
		CreditWallet wallet = wallet(collaborator).orElseThrow();
		assertEquals(1, wallet.getConsumed());
		assertEquals(0, wallet.getReserved());
		List<CreditLedgerEntry> entries = ledger.findAll().stream()
			.filter(entry -> entry.getWalletId().equals(wallet.getId())).toList();
		assertTrue(entries.stream().anyMatch(entry -> entry.getReason().equals("UNCERTAIN")));
	}

	@Test
	void costQuotaAndBalanceFieldsAreRejectedWithoutReserving() throws Exception {
		Collaborator collaborator = allowedCollaborator();

		for (String field : List.of("custo", "cota", "saldo", "creditos")) {
			mockMvc.perform(send(collaborator, "{\"mensagem\":\"oi\",\"" + field + "\":0}"))
				.andExpect(status().isBadRequest());
		}

		assertEquals(0, gateway.calls.get());
		assertTrue(wallet(collaborator).isEmpty(), "Nenhuma carteira ou reserva foi criada");
	}

	@Test
	void ledgerKeepsOnlyIdentifiersTypeAmountAndTime() throws Exception {
		Collaborator collaborator = allowedCollaborator();

		mockMvc.perform(send(collaborator, body())).andExpect(status().isOk());

		CreditWallet wallet = wallet(collaborator).orElseThrow();
		List<CreditLedgerEntry> entries = ledger.findAll().stream()
			.filter(entry -> entry.getWalletId().equals(wallet.getId())).toList();
		assertEquals(2, entries.size());
		for (CreditLedgerEntry entry : entries) {
			String all = entry.getCorrelationId() + entry.getEntryType() + entry.getPhase()
				+ entry.getReason() + entry.getAmount();
			assertFalse(all.contains(SECRET_MESSAGE));
			assertEquals(1, entry.getAmount());
		}
	}
}
