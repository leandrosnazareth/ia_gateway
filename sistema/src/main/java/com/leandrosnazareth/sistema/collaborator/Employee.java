package com.leandrosnazareth.sistema.collaborator;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "employee", uniqueConstraints = @UniqueConstraint(
	name = "uq_employee_oidc_subject", columnNames = "oidc_subject"))
public class Employee {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "employee_id")
	private Long id;

	@Column(name = "oidc_subject", nullable = false, length = 255)
	private String oidcSubject;

	@Column(name = "display_name", nullable = false, length = 255)
	private String displayName;

	@Column(name = "email", length = 320)
	private String email;

	@Column(name = "department", length = 255)
	private String department;

	@Column(name = "created_at", nullable = false)
	private OffsetDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private OffsetDateTime updatedAt;

	protected Employee() {}

	public Employee(String oidcSubject, String displayName, String email,
			String department, OffsetDateTime now) {
		this.oidcSubject = requireText(oidcSubject, "oidcSubject");
		this.displayName = requireText(displayName, "displayName");
		this.email = normalizeOptional(email);
		this.department = normalizeOptional(department);
		this.createdAt = now;
		this.updatedAt = now;
	}

	public void updateProfile(String displayName, String email, String department,
			OffsetDateTime now) {
		this.displayName = requireText(displayName, "displayName");
		this.email = normalizeOptional(email);
		this.department = normalizeOptional(department);
		this.updatedAt = now;
	}

	private static String requireText(String value, String field) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(field + " must not be blank");
		}
		return value.trim();
	}

	private static String normalizeOptional(String value) {
		return value == null || value.isBlank() ? null : value.trim();
	}

	public Long getId() { return id; }
	public String getOidcSubject() { return oidcSubject; }
	public String getDisplayName() { return displayName; }
	public String getEmail() { return email; }
	public String getDepartment() { return department; }
	public OffsetDateTime getCreatedAt() { return createdAt; }
	public OffsetDateTime getUpdatedAt() { return updatedAt; }
}
