package com.leandrosnazareth.sistema.collaborator;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

@Service
public class EmployeeProvisioningService {

	private final EmployeeRepository employeeRepository;
	private final TransactionTemplate transactions;

	public EmployeeProvisioningService(EmployeeRepository employeeRepository,
			PlatformTransactionManager transactionManager) {
		this.employeeRepository = employeeRepository;
		this.transactions = new TransactionTemplate(transactionManager);
	}

	public Employee provision(OidcUser user) {
		String subject = user.getSubject();
		if (subject == null || subject.isBlank()) {
			throw new IllegalArgumentException("OIDC subject must not be blank");
		}
		String displayName = firstNonBlank(user.getFullName(), user.getPreferredUsername(), subject);
		String email = user.getEmail();
		String department = optionalClaim(user.getClaims(), "department");

		try {
			return provisionInTransaction(subject, displayName, email, department);
		} catch (DataIntegrityViolationException concurrentInsert) {
			// A simultaneous first login may win the unique-subject insert. Retry in a
			// fresh transaction so this login updates the row created by the winner.
			return provisionInTransaction(subject, displayName, email, department);
		}
	}

	public Employee provisionLocalDevelopmentUser(String username) {
		if (username == null || username.isBlank()) {
			throw new IllegalArgumentException("Local development username must not be blank");
		}
		String subject = "local-dev:" + username.trim();
		return provisionInTransaction(subject, username.trim(), null, null);
	}

	private Employee provisionInTransaction(String subject, String displayName,
			String email, String department) {
		return transactions.execute(status -> {
			OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
			Employee employee = employeeRepository.findByOidcSubject(subject)
				.map(existing -> {
					existing.updateProfile(displayName, email, department, now);
					return existing;
				})
				.orElseGet(() -> new Employee(subject, displayName, email, department, now));
			return employeeRepository.saveAndFlush(employee);
		});
	}

	private static String optionalClaim(Map<String, Object> claims, String name) {
		Object value = claims.get(name);
		return value instanceof String text && !text.isBlank() ? text : null;
	}

	private static String firstNonBlank(String... values) {
		for (String value : values) {
			if (value != null && !value.isBlank()) {
				return value.trim();
			}
		}
		throw new IllegalArgumentException("OIDC profile has no displayable identity");
	}
}
