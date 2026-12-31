package org.elide.events.domain.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface ISubscriptionService {
	/** Creates the FREE_TRIAL and MONTHLY plans if missing. */
	void initPlans();

	Map<String, Object> view(Integer organizerId);

	/** Fails unless the free trial is unused or the subscription allows it. Call inside the publishing transaction. */
	void checkCanPublish(Integer organizerId);

	void pay(Integer organizerId);

	void setCancelAtPeriodEnd(Integer organizerId, boolean cancel);

	List<Map<String, Object>> overview();

	void changeMonthlyPrice(BigDecimal price);

	/** Demonstration only: makes the period end in the past. */
	void simulateOverdue(Integer organizerId, int days);

	/** Moves overdue subscriptions to their next status and sends the notifications. */
	void refreshAll();
}
