package com.leandrosnazareth.sistema;

import java.util.Locale;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
	void administratorCanReadOverviewWithExplicitUnavailableMetrics() throws Exception {
		mockMvc.perform(get("/admin").with(user("admin.teste").roles("ADMIN")))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Visão geral")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Indicadores indisponíveis")))
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Integração de identidade pendente")));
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
