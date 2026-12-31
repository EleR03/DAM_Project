package org.elide.events.domain.sales;


/** Read model (DTO) filled by a JPQL query. */
public class AttendeeView {
	public final String seatLabel;
	public final String ticketTypeName;
	public final TicketStatus status;
	public final String firstName;
	public final String lastName;
	public final String email;

	public AttendeeView(String seatLabel, String ticketTypeName, TicketStatus status, String firstName, String lastName, String email) {
		this.seatLabel = seatLabel;
		this.ticketTypeName = ticketTypeName;
		this.status = status;
		this.firstName = firstName;
		this.lastName = lastName;
		this.email = email;
	}
}
