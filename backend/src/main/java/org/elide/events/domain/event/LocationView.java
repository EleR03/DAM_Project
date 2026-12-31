package org.elide.events.domain.event;

/** Read model (DTO): a city and venue that has upcoming shows. */
public class LocationView {
	public final String city;
	public final String venueName;

	public LocationView(String city, String venueName) {
		this.city = city;
		this.venueName = venueName;
	}
}
