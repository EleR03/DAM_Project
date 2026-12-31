package org.elide.events.domain.identity;

import java.util.EnumSet;
import java.util.Set;

/** Value object (enum): fine-grained permissions and their default assignment to the roles. */
public enum PermissionCode {
	// participant
	EVENT_VIEW, EVENT_FAVORITE, TICKET_CREATE, TICKET_VIEW_OWN, PROFILE_UPDATE,
	// organizer
	EVENT_CREATE, EVENT_UPDATE_OWN, EVENT_DELETE_OWN, EVENT_VIEW_OWN, EVENT_REPORT_VIEW, TICKET_VALIDATE, SUBSCRIPTION_VIEW,
	// administrator
	USER_MANAGE, ORGANIZER_APPROVE, ORGANIZER_SUSPEND, EVENT_MANAGE, SUBSCRIPTION_MANAGE, REPORT_VIEW, AUDIT_VIEW,
	PAYMENT_CONFIRM;

	public static Set<PermissionCode> defaultsOf(UserRole role) {
		switch (role) {
		case PARTICIPANT:
			return EnumSet.range(EVENT_VIEW, PROFILE_UPDATE);
		case ORGANIZER:
			Set<PermissionCode> organizer = EnumSet.range(EVENT_CREATE, SUBSCRIPTION_VIEW);
			organizer.add(EVENT_VIEW);
			organizer.add(PROFILE_UPDATE);
			return organizer;
		default:
			Set<PermissionCode> admin = EnumSet.range(USER_MANAGE, PAYMENT_CONFIRM);
			admin.add(EVENT_VIEW);
			admin.add(PROFILE_UPDATE);
			return admin;
		}
	}
}
