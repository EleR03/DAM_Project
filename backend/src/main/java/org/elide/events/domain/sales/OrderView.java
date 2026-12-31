package org.elide.events.domain.sales;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Read model (DTO) filled by a JPQL query. */
public class OrderView {
	public final Integer orderId;
	public final String title;
	public final BigDecimal total;
	public final String currency;
	public final OrderStatus status;
	public final LocalDateTime createdAt;

	public OrderView(Integer orderId, String title, BigDecimal total, String currency, OrderStatus status, LocalDateTime createdAt) {
		this.orderId = orderId;
		this.title = title;
		this.total = total;
		this.currency = currency;
		this.status = status;
		this.createdAt = createdAt;
	}
}
