package org.elide.events.domain.services;

import org.elide.events.domain.identity.Permission;
import org.elide.events.domain.identity.PermissionCode;

public interface IPermissionRepository extends IEntityRepository<Permission> {
	Permission findByCode(PermissionCode code);
}
