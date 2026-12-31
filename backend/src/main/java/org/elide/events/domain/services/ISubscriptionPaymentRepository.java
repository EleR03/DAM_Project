package org.elide.events.domain.services;

import java.util.List;

import org.elide.events.domain.subscription.SubscriptionPayment;

public interface ISubscriptionPaymentRepository extends IEntityRepository<SubscriptionPayment> {
	List<SubscriptionPayment> findByOrganizerIdOrderByPaymentIdDesc(Integer organizerId);
}
