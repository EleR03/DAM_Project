package org.elide.events.domain.services;

import java.util.List;
import java.util.Map;

import org.elide.events.domain.identity.UserRole;

public interface IAuthorizationService {
	/** Creates the missing roles with their default permissions. */
	void initRoles();

	/** Permission codes of a role, as stored in the database. */
	List<String> permissionsOf(UserRole role);

	Map<UserRole, List<String>> rolePermissionMatrix();
}
