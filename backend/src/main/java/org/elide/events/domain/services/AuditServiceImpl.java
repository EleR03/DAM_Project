package org.elide.events.domain.services;

import java.time.LocalDateTime;

import org.elide.events.domain.admin.AuditLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("AuditService")
public class AuditServiceImpl implements IAuditService {
	@Autowired private IAuditLogRepository auditRepository;

	@Override
	public void record(Integer actorId, String action, String details) {
		AuditLog log = new AuditLog();
		log.setActorId(actorId);
		log.setAction(action);
		log.setDetails(details);
		log.setCreatedAt(LocalDateTime.now());
		auditRepository.add(log);
	}
}
