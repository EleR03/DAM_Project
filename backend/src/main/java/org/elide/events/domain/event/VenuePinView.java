package org.elide.events.domain.event;

import java.time.LocalDateTime;

/** Read model (DTO) filled by a JPQL query. */
public class VenuePinView {
	public final Integer eventId;
	public final String title;
	public final LocalDateTime startAt;
	public final String venueName;
	public final String city;
	public final Double latitude;
	public final Double longitude;
	public final EventCategory category;

	public VenuePinView(Integer eventId, String title, LocalDateTime startAt, String venueName, String city, Double latitude, Double longitude, EventCategory category) {
		this.eventId = eventId;
		this.title = title;
		this.startAt = startAt;
		this.venueName = venueName;
		this.city = city;
		this.latitude = latitude;
		this.longitude = longitude;
		this.category = category;
	}
}
