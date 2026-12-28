package com.leandrosnazareth.sistema.permissions;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.leandrosnazareth.sistema.collaborator.AuthenticatedEmployeeLookup;
import com.leandrosnazareth.sistema.collaborator.Employee;
import com.leandrosnazareth.sistema.collaborator.EmployeeRepository;

@Service
public class PermissionAdministrationService {

	private final EmployeeRepository employeeRepository;
	private final AuthenticatedEmployeeLookup authenticatedEmployeeLookup;
	private final EmployeePermissionRepository permissionRepository;
	private final PermissionChangeAuditRepository auditRepository;

	public PermissionAdministrationService(EmployeeRepository employeeRepository,
			AuthenticatedEmployeeLookup authenticatedEmployeeLookup,
			EmployeePermissionRepository permissionRepository,
			PermissionChangeAuditRepository auditRepository) {
		this.employeeRepository = employeeRepository;
		this.authenticatedEmployeeLookup = authenticatedEmployeeLookup;
		this.permissionRepository = permissionRepository;
		this.auditRepository = auditRepository;
	}

	@Transactional
	public void setLlamaAccess(Authentication actor, Long targetEmployeeId,
			boolean allowed, String justification) {
		if (actor == null || actor.getAuthorities().stream()
			.noneMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()))) {
			throw new AccessDeniedException("ROLE_ADMIN is required");
		}
		if (justification == null || justification.isBlank() || justification.length() > 1000) {
			throw new IllegalArgumentException("Justification must contain 1 to 1000 characters");
		}

		Employee administrator = authenticatedEmployeeLookup.find(actor)
			.orElseThrow(() -> new IllegalArgumentException("Administrator is not registered locally"));
		Employee target = employeeRepository.findById(targetEmployeeId)
			.orElseThrow(() -> new IllegalArgumentException("Target employee does not exist"));
		EmployeePermissionId permissionId = new EmployeePermissionId(target.getId(),
			LlamaAccessAuthorizationService.DESTINATION);
		EmployeePermission permission = permissionRepository.findById(permissionId).orElse(null);
		boolean previousAllowed = permission != null && permission.isAllowed();
		OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
		if (permission == null) {
			permission = new EmployeePermission(permissionId, allowed, administrator.getId(), now);
		} else {
			permission.change(allowed, administrator.getId(), now);
		}
		permissionRepository.saveAndFlush(permission);
		auditRepository.saveAndFlush(new PermissionChangeAudit(administrator.getId(), target.getId(),
			LlamaAccessAuthorizationService.DESTINATION, previousAllowed, allowed,
			justification.trim(), now));
	}
}
