package com.leandrosnazareth.sistema.permissions;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeePermissionRepository extends JpaRepository<EmployeePermission, EmployeePermissionId> {

	boolean existsByIdEmployeeIdAndIdDestinationKeyAndAllowedTrue(Long employeeId, String destinationKey);
}
