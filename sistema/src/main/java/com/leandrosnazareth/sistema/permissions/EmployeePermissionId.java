package com.leandrosnazareth.sistema.permissions;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class EmployeePermissionId implements Serializable {

	@Column(name = "employee_id")
	private Long employeeId;

	@Column(name = "destination_key", length = 64)
	private String destinationKey;

	protected EmployeePermissionId() {}

	public EmployeePermissionId(Long employeeId, String destinationKey) {
		this.employeeId = Objects.requireNonNull(employeeId);
		this.destinationKey = Objects.requireNonNull(destinationKey);
	}

	public Long getEmployeeId() { return employeeId; }
	public String getDestinationKey() { return destinationKey; }

	@Override
	public boolean equals(Object other) {
		if (this == other) return true;
		if (!(other instanceof EmployeePermissionId that)) return false;
		return Objects.equals(employeeId, that.employeeId)
			&& Objects.equals(destinationKey, that.destinationKey);
	}

	@Override
	public int hashCode() { return Objects.hash(employeeId, destinationKey); }
}
