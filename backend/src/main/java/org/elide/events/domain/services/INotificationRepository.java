package org.elide.events.domain.services;

import java.util.List;

import org.elide.events.domain.participant.Notification;

public interface INotificationRepository extends IEntityRepository<Notification> {
	List<Notification> findByUserIdOrderByNotificationIdDesc(Integer userId);
}
