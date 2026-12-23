package com.leandrosnazareth.sistema.permissions;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "employee_permission")
public class EmployeePermission {

	@EmbeddedId
	private EmployeePermissionId id;

	@Column(name = "allowed", nullable = false)
	private boolean allowed;

	@Column(name = "updated_by_employee_id")
	private Long updatedByEmployeeId;

	@Column(name = "updated_at")
	private OffsetDateTime updatedAt;

	@Version
	@Column(name = "version", nullable = false)
	private long version;

	protected EmployeePermission() {}

	public EmployeePermission(EmployeePermissionId id, boolean allowed,
			Long updatedByEmployeeId, OffsetDateTime updatedAt) {
		this.id = id;
		this.allowed = allowed;
		this.updatedByEmployeeId = updatedByEmployeeId;
		this.updatedAt = updatedAt;
	}

	public EmployeePermissionId getId() { return id; }
	public boolean isAllowed() { return allowed; }
	public Long getUpdatedByEmployeeId() { return updatedByEmployeeId; }
	public OffsetDateTime getUpdatedAt() { return updatedAt; }

	public void change(boolean allowed, Long actorId, OffsetDateTime now) {
		this.allowed = allowed;
		this.updatedByEmployeeId = actorId;
		this.updatedAt = now;
	}
}
