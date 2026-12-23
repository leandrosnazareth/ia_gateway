package com.leandrosnazareth.sistema.permissions;

import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "permission_change_audit")
public class PermissionChangeAudit {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "audit_id")
	private Long id;

	@Column(name = "actor_employee_id", nullable = false)
	private Long actorEmployeeId;

	@Column(name = "target_employee_id", nullable = false)
	private Long targetEmployeeId;

	@Column(name = "destination_key", nullable = false, length = 64)
	private String destinationKey;

	@Column(name = "previous_allowed", nullable = false)
	private boolean previousAllowed;

	@Column(name = "new_allowed", nullable = false)
	private boolean newAllowed;

	@Column(name = "justification", nullable = false, length = 1000)
	private String justification;

	@Column(name = "occurred_at", nullable = false)
	private OffsetDateTime occurredAt;

	protected PermissionChangeAudit() {}

	public PermissionChangeAudit(Long actorEmployeeId, Long targetEmployeeId,
			String destinationKey, boolean previousAllowed, boolean newAllowed,
			String justification, OffsetDateTime occurredAt) {
		this.actorEmployeeId = actorEmployeeId;
		this.targetEmployeeId = targetEmployeeId;
		this.destinationKey = destinationKey;
		this.previousAllowed = previousAllowed;
		this.newAllowed = newAllowed;
		this.justification = justification;
		this.occurredAt = occurredAt;
	}

	public Long getId() { return id; }
	public Long getActorEmployeeId() { return actorEmployeeId; }
	public Long getTargetEmployeeId() { return targetEmployeeId; }
	public String getDestinationKey() { return destinationKey; }
	public boolean isPreviousAllowed() { return previousAllowed; }
	public boolean isNewAllowed() { return newAllowed; }
	public String getJustification() { return justification; }
	public OffsetDateTime getOccurredAt() { return occurredAt; }
}
