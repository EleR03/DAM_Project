package org.elide.events.domain.services;


import org.elide.events.domain.subscription.OrganizerSubscription;

public interface IOrganizerSubscriptionRepository extends IEntityRepository<OrganizerSubscription> {
	OrganizerSubscription findByOrganizerId(Integer organizerId);
}
