package org.elide.events.infrastructure;

import java.time.Clock;
import java.time.LocalDateTime;

import org.elide.events.domain.services.IEventTicketingBusinessWorkflowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/** Releases the seats of expired holds every 30 seconds (CNF14). */
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "app.jobs.expire-holds", havingValue = "true", matchIfMissing = true)
public class HoldExpirationJob {
	@Autowired @Qualifier("EventTicketingBusinessWorkflowServiceFacade")
	private IEventTicketingBusinessWorkflowService workflow;
	@Autowired private Clock clock;

	@Scheduled(initialDelay = 30_000, fixedDelay = 30_000)
	public void expireHolds() {
		workflow.expireHolds(LocalDateTime.now(clock));
	}

	@Autowired private org.elide.events.domain.services.ISubscriptionService subscriptions;

	/** Unpaid subscriptions: past due, grace period, suspended. */
	@Scheduled(initialDelay = 60_000, fixedDelay = 3_600_000)
	public void refreshSubscriptions() {
		subscriptions.refreshAll();
	}
}
