package org.elide.events.domain.event;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Domain Entity View (tuple): consolidated sales data of one event, for organizer reports. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class EventSalesView {
	private Integer eventId;
	private String title;
	private Integer capacity;
	private Integer availableSeats;
	private Integer heldSeats;
	private Integer soldSeats;
	private Integer scannedTickets;
	private Integer notAttended;
	private BigDecimal grossRevenue;
	private BigDecimal occupancyRate; // percent, 2 decimals

	@JsonCreator
	public EventSalesView(@JsonProperty("eventId") Integer eventId, @JsonProperty("title") String title,
			@JsonProperty("capacity") Integer capacity, @JsonProperty("availableSeats") Integer availableSeats,
			@JsonProperty("heldSeats") Integer heldSeats, @JsonProperty("soldSeats") Integer soldSeats,
			@JsonProperty("scannedTickets") Integer scannedTickets, @JsonProperty("notAttended") Integer notAttended,
			@JsonProperty("grossRevenue") BigDecimal grossRevenue, @JsonProperty("occupancyRate") BigDecimal occupancyRate) {
		super();
		this.eventId = eventId;
		this.title = title;
		this.capacity = capacity;
		this.availableSeats = availableSeats;
		this.heldSeats = heldSeats;
		this.soldSeats = soldSeats;
		this.scannedTickets = scannedTickets;
		this.notAttended = notAttended;
		this.grossRevenue = grossRevenue;
		this.occupancyRate = occupancyRate;
	}

	public Integer getEventId() { return eventId; }
	public String getTitle() { return title; }
	public Integer getCapacity() { return capacity; }
	public Integer getAvailableSeats() { return availableSeats; }
	public Integer getHeldSeats() { return heldSeats; }
	public Integer getSoldSeats() { return soldSeats; }
	public Integer getScannedTickets() { return scannedTickets; }
	public Integer getNotAttended() { return notAttended; }
	public BigDecimal getGrossRevenue() { return grossRevenue; }
	public BigDecimal getOccupancyRate() { return occupancyRate; }

	@Override
	public String toString() {
		return "EventSalesView [eventId=" + eventId + ", title=" + title + ", capacity=" + capacity
				+ ", available=" + availableSeats + ", held=" + heldSeats + ", sold=" + soldSeats
				+ ", scanned=" + scannedTickets + ", notAttended=" + notAttended
				+ ", grossRevenue=" + grossRevenue + ", occupancyRate=" + occupancyRate + "%]";
	}
}
