package org.elide.events.domain.services;


import org.elide.events.domain.subscription.SubscriptionPlan;

public interface ISubscriptionPlanRepository extends IEntityRepository<SubscriptionPlan> {
	SubscriptionPlan findByName(String name);
}
