package com.leandrosnazareth.sistema.permissions;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PermissionChangeAuditRepository extends JpaRepository<PermissionChangeAudit, Long> {}
