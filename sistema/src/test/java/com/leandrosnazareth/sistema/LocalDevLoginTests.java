package com.leandrosnazareth.sistema;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.leandrosnazareth.sistema.collaborator.Employee;
import com.leandrosnazareth.sistema.collaborator.EmployeeRepository;
import com.leandrosnazareth.sistema.permissions.LlamaAccessAuthorizationService;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
	"spring.datasource.url=jdbc:h2:mem:local_dev_login_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
	"spring.datasource.username=sa",
	"spring.datasource.password=",
	"spring.security.user.name=admin.local",
	"spring.security.user.password=test-only-password",
	"spring.security.user.roles=ADMIN"
})
@AutoConfigureMockMvc
@ActiveProfiles({"local", "dev-login"})
class LocalDevLoginTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private EmployeeRepository employeeRepository;

	@Autowired
	private LlamaAccessAuthorizationService llamaAccessAuthorizationService;

	@Test
	void localAdminCanLogInAndOpenPortalWithoutOidc() throws Exception {
		var result = mockMvc.perform(formLogin().user("admin.local")
			.password("test-only-password"))
			.andExpect(status().is3xxRedirection())
			.andReturn();
		MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
		assertNotNull(session);
		mockMvc.perform(get("/").session(session))
			.andExpect(status().isOk())
			.andExpect(content().string(org.hamcrest.Matchers.containsString("Acesso não liberado")));
		mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
			.get("/admin/colaboradores").session(session))
			.andExpect(status().isOk());

		Employee target = employeeRepository.saveAndFlush(new Employee(
			"local-dev-target:" + UUID.randomUUID(), "Alvo local", null, null, OffsetDateTime.now()));
		mockMvc.perform(post("/admin/colaboradores/llama")
				.param("employeeId", target.getId().toString())
				.param("allowed", "true")
				.param("justification", "Teste do administrador local")
				.session(session)
				.with(csrf()))
			.andExpect(status().is3xxRedirection());
		assertTrue(llamaAccessAuthorizationService.isAllowed(target.getId()));
	}
}
