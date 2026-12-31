package org.elide.events.domain.participant;

import org.elide.events.domain.event.EventCategory;
import javax.persistence.*;

/** A category a user wants to hear about. */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = { "userId", "category" }))
public class CategorySubscription {
	@Id @GeneratedValue
	private Integer subscriptionId;
	private Integer userId;
	@Enumerated(EnumType.STRING)
	private EventCategory category;

	public Integer getSubscriptionId() { return subscriptionId; }
	public Integer getUserId() { return userId; }
	public void setUserId(Integer userId) { this.userId = userId; }
	public EventCategory getCategory() { return category; }
	public void setCategory(EventCategory category) { this.category = category; }
}
