package org.elide.events.domain.event;

import java.time.LocalDateTime;

/** Read model (DTO) filled by a JPQL query. */
public class EventCardView {
	public final Integer eventId;
	public final String title;
	public final EventCategory category;
	public final LocalDateTime startAt;
	public final EventStatus status;
	public final LocalDateTime lastViewedAt;
	public final Integer viewCount;

	public EventCardView(Integer eventId, String title, EventCategory category, LocalDateTime startAt, EventStatus status, LocalDateTime lastViewedAt, Integer viewCount) {
		this.eventId = eventId;
		this.title = title;
		this.category = category;
		this.startAt = startAt;
		this.status = status;
		this.lastViewedAt = lastViewedAt;
		this.viewCount = viewCount;
	}
}
