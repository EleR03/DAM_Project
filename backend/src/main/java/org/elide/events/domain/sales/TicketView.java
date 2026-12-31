package org.elide.events.domain.sales;

/** DTO: what the owner of a ticket gets: the QR content and the event, nothing else. */
public class TicketView {
	public final Integer ticketId;
	public final String qrToken;
	public final Integer eventId;
	public final String eventTitle;

	public TicketView(Integer ticketId, String qrToken, Integer eventId, String eventTitle) {
		this.ticketId = ticketId;
		this.qrToken = qrToken;
		this.eventId = eventId;
		this.eventTitle = eventTitle;
	}
}
