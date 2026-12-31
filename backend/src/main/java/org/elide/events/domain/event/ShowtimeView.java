package org.elide.events.domain.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** DTO: one show of the programme, without seats. */
public class ShowtimeView {
	public final Integer eventId;
	public final String title;
	public final LocalDateTime startAt;
	public final Integer hallId;
	public final String hallName;
	public final String venueName;
	public final String city;
	public final BigDecimal basePrice;
	public final String currency;
	public final Long availableSeats;
	public final EventCategory category;

	public ShowtimeView(Integer eventId, String title, LocalDateTime startAt, Integer hallId, String hallName, String venueName, String city, BigDecimal basePrice, String currency, Long availableSeats, EventCategory category) {
		this.eventId = eventId;
		this.title = title;
		this.startAt = startAt;
		this.hallId = hallId;
		this.hallName = hallName;
		this.venueName = venueName;
		this.city = city;
		this.basePrice = basePrice;
		this.currency = currency;
		this.availableSeats = availableSeats;
		this.category = category;
	}
}
