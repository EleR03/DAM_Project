package org.elide.events.domain.admin;

import java.time.LocalDateTime;

import javax.persistence.*;

/** Administrative actions. */
@Entity
public class AuditLog {
	@Id @GeneratedValue
	private Integer auditId;
	private Integer actorId;
	private String action;
	@Column(length = 1000)
	private String details;
	private LocalDateTime createdAt;

	public Integer getAuditId() { return auditId; }
	public Integer getActorId() { return actorId; }
	public void setActorId(Integer actorId) { this.actorId = actorId; }
	public String getAction() { return action; }
	public void setAction(String action) { this.action = action; }
	public String getDetails() { return details; }
	public void setDetails(String details) { this.details = details; }
	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
