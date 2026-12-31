package org.elide.events.domain.services;

import org.elide.events.domain.organizer.OrganizerApplication;

public interface IOrganizerApplicationService {
	void submit(Integer userId, OrganizerApplication application);

	void approve(Integer adminId, Integer applicationId);

	void reject(Integer adminId, Integer applicationId, String reason);
}
