package org.elide.events.domain.services;

import java.util.List;

import org.elide.events.domain.event.EventCategory;
import org.elide.events.domain.participant.CategorySubscription;

public interface ICategorySubscriptionRepository extends IEntityRepository<CategorySubscription> {
	List<CategorySubscription> findByUserId(Integer userId);

	List<CategorySubscription> findByCategory(EventCategory category);
}
