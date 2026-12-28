package com.leandrosnazareth.sistema;

import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.Locale;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.leandrosnazareth.sistema.collaborator.Employee;
import com.leandrosnazareth.sistema.collaborator.EmployeeRepository;
import com.leandrosnazareth.sistema.permissions.EmployeePermission;
import com.leandrosnazareth.sistema.permissions.EmployeePermissionId;
import com.leandrosnazareth.sistema.permissions.EmployeePermissionRepository;
import com.leandrosnazareth.sistema.permissions.LlamaAccessAuthorizationService;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PortalWebSecurityTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private TemplateEngine templateEngine;

	@Autowired
	private EmployeeRepository employeeRepository;

	@Autowired
	private EmployeePermissionRepository employeePermissionRepository;

	@Autowired
	private LlamaAccessAuthorizationService llamaAccessAuthorizationService;

	@Test
	void unauthenticatedRequestsCannotReadPortalPages() throws Exception {
		mockMvc.perform(get("/"))
			.andExpect(status().is3xxRedirection());
		mockMvc.perform(get("/admin"))
			.andExpect(status().is3xxRedirection());
	}

	@Test
	void authenticatedCollaboratorCanReadHomeButCannotReadAdminArea() throws Exception {
		mockMvc.perform(get("/").with(user("colaborador.teste").roles("USER")))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Olá, colaborador.teste!")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Histórico indisponível")));

		mockMvc.perform(get("/admin").with(user("colaborador.teste").roles("USER")))
			.andExpect(status().isForbidden());
	}

	@Test
	void homeShowsPersistedLlamaPermissionSeparatelyFromUnavailableIntegration() throws Exception {
		String subject = "home.allowed-" + UUID.randomUUID();
		Employee employee = employeeRepository.saveAndFlush(employee(subject, "Colaborador autorizado"));
		employeePermissionRepository.saveAndFlush(new EmployeePermission(
			new EmployeePermissionId(employee.getId(), LlamaAccessAuthorizationService.DESTINATION),
			true, null, OffsetDateTime.now()));

		mockMvc.perform(get("/").with(SecurityMockMvcRequestPostProcessors.oidcLogin()
			.idToken(token -> token.subject(subject))))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Acesso liberado")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Integração indisponível")));
	}

	@Test
	void homeDeniesLlamaAccessWhenAuthenticatedIdentityHasNoLocalEmployeeRecord() throws Exception {
		mockMvc.perform(get("/").with(user("identidade.sem-registro").roles("USER")))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Acesso não liberado")));
	}

	@Test
	void administratorCanReadOverviewWithExplicitUnavailableMetrics() throws Exception {
		mockMvc.perform(get("/admin").with(user("admin.teste").roles("ADMIN")))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Visão geral")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Indicadores indisponíveis")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Integração de identidade pendente")));
	}

	@Test
	void administratorCanSearchCollaboratorsAndOrdinaryUserCannotOpenDirectory() throws Exception {
		String search = "BuscaMVC-" + UUID.randomUUID();
		employeeRepository.saveAndFlush(employee("sub-" + UUID.randomUUID(), search));

		mockMvc.perform(get("/admin/colaboradores").param("q", search)
				.with(user("admin.directory-test").roles("ADMIN")))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString(search)))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Negado")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Justificativa")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"_csrf\"")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("aria-current=\"page\"")));

		mockMvc.perform(get("/admin/colaboradores").with(user("colaborador.teste").roles("USER")))
			.andExpect(status().isForbidden());
	}

	@Test
	void collaboratorDirectoryExplainsEmptySearchResults() throws Exception {
		mockMvc.perform(get("/admin/colaboradores")
				.param("q", "SemResultado-" + UUID.randomUUID())
				.with(user("admin.empty-test").roles("ADMIN")))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Nenhum colaborador encontrado")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Ajuste a busca ou o filtro")));
	}

	@Test
	void administratorCanGrantAccessByPostButOrdinaryUserIsDeniedEvenWithCsrf() throws Exception {
		String adminSubject = "admin.mvc-" + UUID.randomUUID();
		Employee admin = employeeRepository.saveAndFlush(employee(adminSubject, "Admin MVC"));
		Employee target = employeeRepository.saveAndFlush(employee("target.mvc-" + UUID.randomUUID(), "Alvo MVC"));
		mockMvc.perform(post("/admin/colaboradores/llama")
				.param("employeeId", target.getId().toString())
				.param("allowed", "true")
				.param("justification", "Concessao de teste MVC")
				.with(SecurityMockMvcRequestPostProcessors.oidcLogin()
					.idToken(token -> token.subject(adminSubject))
					.authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN")))
				.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(status().is3xxRedirection());
		assertTrue(llamaAccessAuthorizationService.isAllowed(target.getId()));

		Employee noCsrfTarget = employeeRepository.saveAndFlush(employee(
			"target.no-csrf-" + UUID.randomUUID(), "Alvo sem CSRF"));
		mockMvc.perform(post("/admin/colaboradores/llama")
				.param("employeeId", noCsrfTarget.getId().toString())
				.param("allowed", "true")
				.param("justification", "Requisicao sem token" )
				.with(SecurityMockMvcRequestPostProcessors.oidcLogin()
					.idToken(token -> token.subject(adminSubject))
					.authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))))
			.andExpect(status().isForbidden());
		assertTrue(!llamaAccessAuthorizationService.isAllowed(noCsrfTarget.getId()));

		mockMvc.perform(post("/admin/colaboradores/llama")
				.param("employeeId", target.getId().toString())
				.param("allowed", "false")
				.param("justification", "Tentativa de colaborador")
				.with(user("colaborador.mvc").roles("USER"))
				.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(status().isForbidden());
		assertTrue(llamaAccessAuthorizationService.isAllowed(target.getId()));
	}

	private static Employee employee(String subject, String name) {
		return new Employee(subject, name, null, "Departamento de teste", OffsetDateTime.now());
	}

	@Test
	void sharedStateFragmentRendersLoadingEmptyUnavailableAndErrorStates() {
		for (String kind : new String[] { "loading", "empty", "unavailable", "error" }) {
			Context context = new Context(Locale.forLanguageTag("pt-BR"));
			context.setVariable("kind", kind);
			context.setVariable("heading", "Estado " + kind);
			context.setVariable("message", "Mensagem de " + kind);
			String html = templateEngine.process("fragments/state", context);

			assertTrue(html.contains("portal-state " + kind), "Classe do estado " + kind);
			assertTrue(html.contains("Estado " + kind), "Título do estado " + kind);
			assertTrue(html.contains("Mensagem de " + kind), "Mensagem do estado " + kind);
			assertTrue(html.contains(kind.equals("error") ? "role=\"alert\"" : "role=\"status\""),
				"Semântica acessível do estado " + kind);
		}
	}
}
