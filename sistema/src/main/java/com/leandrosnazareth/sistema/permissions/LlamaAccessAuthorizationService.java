package com.leandrosnazareth.sistema.permissions;

import org.springframework.stereotype.Service;

@Service
public class LlamaAccessAuthorizationService {

	public static final String DESTINATION = "LLAMA_LOCAL";

	private final EmployeePermissionRepository permissionRepository;

	public LlamaAccessAuthorizationService(EmployeePermissionRepository permissionRepository) {
		this.permissionRepository = permissionRepository;
	}

	public boolean isAllowed(Long employeeId) {
		return employeeId != null && permissionRepository
			.existsByIdEmployeeIdAndIdDestinationKeyAndAllowedTrue(employeeId, DESTINATION);
	}
}
