package org.elide.events.domain.services;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import org.elide.events.domain.identity.Permission;
import org.elide.events.domain.identity.PermissionCode;
import org.elide.events.domain.identity.Role;
import org.elide.events.domain.identity.UserRole;
import org.elide.events.infrastructure.ITransactionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("AuthorizationService")
public class AuthorizationServiceImpl implements IAuthorizationService {
	private static Logger logger = Logger.getLogger(AuthorizationServiceImpl.class.getName());

	@Autowired private IRoleRepository roleRepository;
	@Autowired private IPermissionRepository permissionRepository;
	@Autowired private ITransactionManager transactionManager;

	@Override
	public void initRoles() {
		transactionManager.runInTransaction(() -> {
			for (UserRole name : UserRole.values()) {
				Role role = roleRepository.findByName(name);
				boolean isNew = role == null;
				if (isNew)
					role = new Role(name);
				for (PermissionCode code : PermissionCode.defaultsOf(name)) {
					Permission permission = permissionRepository.findByCode(code);
					if (permission == null)
						permission = permissionRepository.add(new Permission(code));
					Permission added = permission;
					if (role.getPermissions().stream().noneMatch(p -> p.getCode() == added.getCode()))
						role.getPermissions().add(added);
				}
				// databases created by an older version may hold permissions the role no longer has
				role.getPermissions().removeIf(p -> !PermissionCode.defaultsOf(name).contains(p.getCode()));
				if (isNew) {
					roleRepository.add(role);
					logger.info(">>> Role created: " + name);
				}
			}
		});
	}

	@Override
	public List<String> permissionsOf(UserRole name) {
		Role role = roleRepository.findByName(name);
		if (role == null)
			return List.of();
		return role.getPermissions().stream().map(p -> p.getCode().name()).sorted().collect(Collectors.toList());
	}

	@Override
	public Map<UserRole, List<String>> rolePermissionMatrix() {
		Map<UserRole, List<String>> matrix = new EnumMap<>(UserRole.class);
		for (UserRole role : UserRole.values())
			matrix.put(role, permissionsOf(role));
		return matrix;
	}
}
