package org.elide.events.domain.subscription;

/** Value object (enum): life cycle of an organizer subscription. */
public enum SubscriptionStatus {
	TRIAL, ACTIVE, PAST_DUE, GRACE_PERIOD, SUSPENDED, CANCELLED, EXPIRED
}
