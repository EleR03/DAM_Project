package org.elide.events.domain.services;

import org.elide.events.domain.identity.Role;
import org.elide.events.domain.identity.UserRole;

public interface IRoleRepository extends IEntityRepository<Role> {
	Role findByName(UserRole name);
}
