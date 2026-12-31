package org.elide.events.security;

import org.elide.events.domain.identity.UserRole;

/** Principal of the current request, built from the database row and not from client parameters. */
public class AuthUser {
	private final Integer id;
	private final UserRole role;

	public AuthUser(Integer id, UserRole role) {
		this.id = id;
		this.role = role;
	}

	public Integer getId() { return id; }
	public UserRole getRole() { return role; }
}
