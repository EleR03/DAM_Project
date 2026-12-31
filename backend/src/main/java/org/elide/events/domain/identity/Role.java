package org.elide.events.domain.identity;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;

/** Aggregate root: a role and its permissions (table RolePermission). */
@Entity
public class Role implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id @GeneratedValue
	private Integer roleId;

	@Enumerated(EnumType.STRING)
	@Column(unique = true, nullable = false)
	private UserRole name;

	@ManyToMany(fetch = FetchType.EAGER)
	@JoinTable(name = "RolePermission", joinColumns = @JoinColumn(name = "roleId"),
			inverseJoinColumns = @JoinColumn(name = "permissionId"))
	private Set<Permission> permissions = new HashSet<>();

	public Role() {
		super();
	}

	public Role(UserRole name) {
		super();
		this.name = name;
	}

	public UserRole getName() { return name; }
	public Set<Permission> getPermissions() { return permissions; }
}
