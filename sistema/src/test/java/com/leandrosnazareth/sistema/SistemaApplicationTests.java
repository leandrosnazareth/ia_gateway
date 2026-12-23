package com.leandrosnazareth.sistema;

import java.time.OffsetDateTime;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.access.AccessDeniedException;

import com.leandrosnazareth.sistema.collaborator.Employee;
import com.leandrosnazareth.sistema.collaborator.EmployeeProvisioningService;
import com.leandrosnazareth.sistema.collaborator.EmployeeRepository;
import com.leandrosnazareth.sistema.permissions.LlamaAccessAuthorizationService;
import com.leandrosnazareth.sistema.permissions.PermissionAdministrationService;
import com.leandrosnazareth.sistema.permissions.PermissionChangeAuditRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@SpringBootTest
@ActiveProfiles("test")
class SistemaApplicationTests {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private EmployeeRepository employeeRepository;

	@Autowired
	private EmployeeProvisioningService employeeProvisioningService;

	@Autowired
	private LlamaAccessAuthorizationService llamaAccessAuthorizationService;

	@Autowired
	private PermissionAdministrationService permissionAdministrationService;

	@Autowired
	private PermissionChangeAuditRepository auditRepository;

	@Test
	void contextLoads() {
	}

	@Test
	void flywayCreatesCollaboratorPermissionAndAuditTables() {
		assertEquals(1, tableCount("employee"));
		assertEquals(1, tableCount("employee_permission"));
		assertEquals(1, tableCount("permission_change_audit"));
	}

	@Test
	void employeeSubjectIsUniqueAndSearchFindsNameOrDepartment() {
		OffsetDateTime now = OffsetDateTime.now();
		String nameSearch = "NomeBusca-" + UUID.randomUUID();
		String departmentSearch = "DeptoBusca-" + UUID.randomUUID();
		employeeRepository.saveAndFlush(new Employee("sub-employee-a", nameSearch,
			"synthetic-a@example.test", "Pesquisa", now));
		employeeRepository.saveAndFlush(new Employee("sub-employee-b", "Outra Pessoa",
			"synthetic-b@example.test", departmentSearch, now));

		assertEquals(1, employeeRepository
			.findByDisplayNameContainingIgnoreCaseOrDepartmentContainingIgnoreCase(
				nameSearch.toLowerCase(), nameSearch.toLowerCase(), PageRequest.of(0, 10))
			.getTotalElements());
		assertEquals(1, employeeRepository
			.findByDisplayNameContainingIgnoreCaseOrDepartmentContainingIgnoreCase(
				departmentSearch.toLowerCase(), departmentSearch.toLowerCase(), PageRequest.of(0, 10))
			.getTotalElements());
		assertThrows(DataIntegrityViolationException.class, () ->
			employeeRepository.saveAndFlush(new Employee("sub-employee-a", "Duplicado",
				null, null, now)));
	}

	@Test
	void firstAndRepeatedLoginUpdateProfileWithoutCreatingPermission() {
		String subject = "synthetic-" + UUID.randomUUID();
		Employee first = employeeProvisioningService.provision(oidcUser(subject,
			"Pessoa Inicial", "initial@example.test", "Pesquisa"));
		Employee repeated = employeeProvisioningService.provision(oidcUser(subject,
			"Pessoa Atualizada", "updated@example.test", "Operacoes"));

		assertEquals(first.getId(), repeated.getId());
		assertEquals("Pessoa Atualizada", repeated.getDisplayName());
		assertEquals("updated@example.test", repeated.getEmail());
		assertEquals("Operacoes", repeated.getDepartment());
		assertEquals(1, jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM employee WHERE oidc_subject = ?", Integer.class, subject));
		assertEquals(0, jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM employee_permission WHERE employee_id = ?", Integer.class,
			repeated.getId()));
	}

	@Test
	void missingDepartmentRemainsNullAndConcurrentFirstLoginsCreateOneEmployee() throws Exception {
		String noDepartmentSubject = "synthetic-" + UUID.randomUUID();
		Employee noDepartment = employeeProvisioningService.provision(oidcUser(
			noDepartmentSubject, "Sem Departamento", null, null));
		assertNull(noDepartment.getDepartment());

		String concurrentSubject = "synthetic-" + UUID.randomUUID();
		CountDownLatch ready = new CountDownLatch(2);
		CountDownLatch start = new CountDownLatch(1);
		try (var executor = Executors.newFixedThreadPool(2)) {
			Future<Employee> first = executor.submit(() -> {
				ready.countDown();
				start.await();
				return employeeProvisioningService.provision(oidcUser(concurrentSubject,
					"Login Paralelo A", "a@example.test", null));
			});
			Future<Employee> second = executor.submit(() -> {
				ready.countDown();
				start.await();
				return employeeProvisioningService.provision(oidcUser(concurrentSubject,
					"Login Paralelo B", "b@example.test", null));
			});
			ready.await();
			start.countDown();
			assertNotNull(first.get().getId());
			assertNotNull(second.get().getId());
		}
		assertEquals(1, jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM employee WHERE oidc_subject = ?", Integer.class, concurrentSubject));
	}

	@Test
	void llamaAccessDefaultsDeniedAndGrantThenRevokeIsReadFromDatabase() {
		String actorSubject = "admin-" + UUID.randomUUID();
		String targetSubject = "target-" + UUID.randomUUID();
		Employee actor = employeeProvisioningService.provision(oidcUser(actorSubject,
			"Admin Sintetico", null, null));
		Employee target = employeeProvisioningService.provision(oidcUser(targetSubject,
			"Camila Sintetica", null, null));
		var admin = UsernamePasswordAuthenticationToken.authenticated(actorSubject, "",
			List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

		assertEquals(false, llamaAccessAuthorizationService.isAllowed(target.getId()));
		permissionAdministrationService.setLlamaAccess(admin, target.getId(), true, "Teste de concessao");
		assertEquals(true, llamaAccessAuthorizationService.isAllowed(target.getId()));
		permissionAdministrationService.setLlamaAccess(admin, target.getId(), false, "Teste de revogacao");
		assertEquals(false, llamaAccessAuthorizationService.isAllowed(target.getId()));

		var events = auditRepository.findAll().stream()
			.filter(event -> event.getTargetEmployeeId().equals(target.getId())).toList();
		assertEquals(2, events.size());
		assertEquals(actor.getId(), events.get(0).getActorEmployeeId());
		assertEquals(LlamaAccessAuthorizationService.DESTINATION, events.get(0).getDestinationKey());
		assertEquals(false, events.get(0).isPreviousAllowed());
		assertEquals(true, events.get(0).isNewAllowed());
		assertEquals("Teste de concessao", events.get(0).getJustification());
		assertEquals(ZoneOffset.UTC, events.get(0).getOccurredAt().getOffset());
		assertEquals(true, events.get(1).isPreviousAllowed());
		assertEquals(false, events.get(1).isNewAllowed());
	}

	@Test
	void ordinaryUserCannotChangePermissionAndAuditFailureRollsBackPermission() {
		String actorSubject = "admin-" + UUID.randomUUID();
		String targetSubject = "target-" + UUID.randomUUID();
		Employee actor = employeeProvisioningService.provision(oidcUser(actorSubject,
			"Admin Sintetico", null, null));
		Employee target = employeeProvisioningService.provision(oidcUser(targetSubject,
			"Camila Sintetica", null, null));
		var ordinaryUser = UsernamePasswordAuthenticationToken.authenticated(actorSubject, "",
			List.of(new SimpleGrantedAuthority("ROLE_USER")));
		assertThrows(AccessDeniedException.class, () -> permissionAdministrationService
			.setLlamaAccess(ordinaryUser, target.getId(), true, "Tentativa negada"));
		assertEquals(false, llamaAccessAuthorizationService.isAllowed(target.getId()));

		jdbcTemplate.execute("ALTER TABLE permission_change_audit ADD CONSTRAINT ck_test_audit_failure "
			+ "CHECK (justification <> 'cause audit failure')");
		try {
			var admin = UsernamePasswordAuthenticationToken.authenticated(actorSubject, "",
				List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
			assertThrows(DataIntegrityViolationException.class, () -> permissionAdministrationService
				.setLlamaAccess(admin, target.getId(), true, "cause audit failure"));
		} finally {
			jdbcTemplate.execute("ALTER TABLE permission_change_audit DROP CONSTRAINT ck_test_audit_failure");
		}
		assertEquals(false, llamaAccessAuthorizationService.isAllowed(target.getId()));
		assertEquals(0, jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM permission_change_audit WHERE target_employee_id = ?",
			Integer.class, target.getId()));
	}

	private static OidcUser oidcUser(String subject, String name, String email, String department) {
		Map<String, Object> claims = new java.util.HashMap<>();
		claims.put("sub", subject);
		claims.put("name", name);
		if (email != null) claims.put("email", email);
		if (department != null) claims.put("department", department);
		Instant issuedAt = Instant.now();
		OidcIdToken token = new OidcIdToken("synthetic-token", issuedAt,
			issuedAt.plusSeconds(60), claims);
		return new DefaultOidcUser(List.of(new SimpleGrantedAuthority("OIDC_USER")), token, "sub");
	}

	private int tableCount(String tableName) {
		return jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM information_schema.tables WHERE LOWER(table_name) = ?",
			Integer.class,
			tableName);
	}
}
