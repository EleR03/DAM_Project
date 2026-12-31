package org.elide.events.domain.sales;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Read model (DTO): one paid order of an organizer's event. */
public class SaleView {
	public final Integer orderId;
	public final String title;
	public final String firstName;
	public final String lastName;
	public final Long tickets;
	public final BigDecimal total;
	public final String currency;
	public final LocalDateTime createdAt;

	public SaleView(Integer orderId, String title, String firstName, String lastName, Long tickets, BigDecimal total,
			String currency, LocalDateTime createdAt) {
		this.orderId = orderId;
		this.title = title;
		this.firstName = firstName;
		this.lastName = lastName;
		this.tickets = tickets;
		this.total = total;
		this.currency = currency;
		this.createdAt = createdAt;
	}
}
