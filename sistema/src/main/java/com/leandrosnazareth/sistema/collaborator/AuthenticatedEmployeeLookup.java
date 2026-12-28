package com.leandrosnazareth.sistema.collaborator;

import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
public class AuthenticatedEmployeeLookup {

	private final EmployeeRepository employeeRepository;

	public AuthenticatedEmployeeLookup(EmployeeRepository employeeRepository) {
		this.employeeRepository = employeeRepository;
	}

	public Optional<Employee> find(Authentication authentication) {
		if (authentication == null) {
			return Optional.empty();
		}
		Object principal = authentication.getPrincipal();
		String subject = principal instanceof OidcUser oidcUser
			? oidcUser.getSubject()
			: principal instanceof UserDetails
				? "local-dev:" + authentication.getName()
				: authentication.getName();
		return employeeRepository.findByOidcSubject(subject);
	}
}
