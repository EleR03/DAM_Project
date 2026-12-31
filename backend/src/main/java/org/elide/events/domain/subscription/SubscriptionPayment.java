package org.elide.events.domain.subscription;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

/** Entity: one payment of a subscription period (also the line shown as invoice). */
@Entity
public class SubscriptionPayment {
	@Id @GeneratedValue
	private Integer paymentId;
	private Integer organizerId;
	private BigDecimal amount;
	private String currency;
	private LocalDateTime paidAt;
	private LocalDateTime periodStart;
	private LocalDateTime periodEnd;

	protected SubscriptionPayment() {
	}

	public SubscriptionPayment(Integer organizerId, BigDecimal amount, String currency, LocalDateTime paidAt,
			LocalDateTime periodStart, LocalDateTime periodEnd) {
		this.organizerId = organizerId;
		this.amount = amount;
		this.currency = currency;
		this.paidAt = paidAt;
		this.periodStart = periodStart;
		this.periodEnd = periodEnd;
	}

	public Integer getPaymentId() { return paymentId; }
	public Integer getOrganizerId() { return organizerId; }
	public BigDecimal getAmount() { return amount; }
	public String getCurrency() { return currency; }
	public LocalDateTime getPaidAt() { return paidAt; }
	public LocalDateTime getPeriodStart() { return periodStart; }
	public LocalDateTime getPeriodEnd() { return periodEnd; }
}
