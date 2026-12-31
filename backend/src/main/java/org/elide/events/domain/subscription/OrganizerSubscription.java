package org.elide.events.domain.subscription;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

/** Aggregate root: the paid subscription of one organizer (there is no row during the free trial). */
@Entity
public class OrganizerSubscription {
	@Id @GeneratedValue
	private Integer subscriptionId;
	@Column(unique = true)
	private Integer organizerId;
	@Enumerated(EnumType.STRING)
	private SubscriptionStatus status;
	private LocalDateTime currentPeriodEnd;
	private boolean cancelAtPeriodEnd;
	private LocalDateTime lastPaymentAt;

	protected OrganizerSubscription() {
	}

	public OrganizerSubscription(Integer organizerId) {
		this.organizerId = organizerId;
	}

	/** A payment buys one more period, added to the running one if there is time left. */
	public LocalDateTime pay(LocalDateTime now, int days) {
		LocalDateTime start = currentPeriodEnd != null && currentPeriodEnd.isAfter(now) ? currentPeriodEnd : now;
		currentPeriodEnd = start.plusDays(days);
		status = SubscriptionStatus.ACTIVE;
		cancelAtPeriodEnd = false;
		lastPaymentAt = now;
		return start;
	}

	/** Unpaid: 3 days past due, then grace until day 10, then suspended. */
	public SubscriptionStatus statusAt(LocalDateTime now) {
		if (now.isBefore(currentPeriodEnd))
			return SubscriptionStatus.ACTIVE;
		if (cancelAtPeriodEnd)
			return SubscriptionStatus.CANCELLED;
		if (now.isBefore(currentPeriodEnd.plusDays(3)))
			return SubscriptionStatus.PAST_DUE;
		return now.isBefore(currentPeriodEnd.plusDays(10)) ? SubscriptionStatus.GRACE_PERIOD : SubscriptionStatus.SUSPENDED;
	}

	public Integer getOrganizerId() { return organizerId; }
	public SubscriptionStatus getStatus() { return status; }
	public void setStatus(SubscriptionStatus status) { this.status = status; }
	public LocalDateTime getCurrentPeriodEnd() { return currentPeriodEnd; }
	public void setCurrentPeriodEnd(LocalDateTime currentPeriodEnd) { this.currentPeriodEnd = currentPeriodEnd; }
	public boolean isCancelAtPeriodEnd() { return cancelAtPeriodEnd; }
	public void setCancelAtPeriodEnd(boolean cancelAtPeriodEnd) { this.cancelAtPeriodEnd = cancelAtPeriodEnd; }
	public LocalDateTime getLastPaymentAt() { return lastPaymentAt; }
}
