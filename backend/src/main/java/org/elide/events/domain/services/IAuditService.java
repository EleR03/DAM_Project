package org.elide.events.domain.services;


public interface IAuditService {
	void record(Integer actorId, String action, String details);
}
