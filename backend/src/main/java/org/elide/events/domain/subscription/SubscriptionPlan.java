package org.elide.events.domain.subscription;

import java.math.BigDecimal;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

/** Entity: FREE_TRIAL (one published event) or MONTHLY. */
@Entity
public class SubscriptionPlan {
	@Id @GeneratedValue
	private Integer planId;
	@Column(unique = true)
	private String name;
	private BigDecimal price;
	private String currency = "RON";

	protected SubscriptionPlan() {
	}

	public SubscriptionPlan(String name, BigDecimal price) {
		this.name = name;
		this.price = price;
	}

	public String getName() { return name; }
	public BigDecimal getPrice() { return price; }
	public void setPrice(BigDecimal price) { this.price = price; }
	public String getCurrency() { return currency; }
}
