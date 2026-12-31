package org.elide.events.domain.identity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

/** Entity: one permission (RBAC). */
@Entity
public class Permission implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id @GeneratedValue
	private Integer permissionId;

	@Enumerated(EnumType.STRING)
	@Column(unique = true, nullable = false)
	private PermissionCode code;

	public Permission() {
		super();
	}

	public Permission(PermissionCode code) {
		super();
		this.code = code;
	}

	public PermissionCode getCode() { return code; }
}
