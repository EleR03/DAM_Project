package org.elide.events.domain.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Read model (DTO) filled by a JPQL query. */
public class EventStatView {
	public final Integer eventId;
	public final String title;
	public final EventCategory category;
	public final EventStatus status;
	public final LocalDateTime startAt;
	public final Long capacity;
	public final Long sold;
	public final BigDecimal revenue;

	public EventStatView(Integer eventId, String title, EventCategory category, EventStatus status, LocalDateTime startAt, Long capacity, Long sold, BigDecimal revenue) {
		this.eventId = eventId;
		this.title = title;
		this.category = category;
		this.status = status;
		this.startAt = startAt;
		this.capacity = capacity;
		this.sold = sold;
		this.revenue = revenue;
	}
}
