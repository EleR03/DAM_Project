package org.elide.events.domain.services;

import java.util.List;

import org.elide.events.domain.sales.Order;
import org.elide.events.domain.sales.OrderStatus;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IOrderRepository extends IEntityRepository<Order> {
	@org.springframework.data.jpa.repository.Query("select new org.elide.events.domain.sales.OrderView(o.orderId, e.title, o.total, o.currency, o.status, o.createdAt) "
			+ "from SalesOrder o, Event e where e.eventId = o.eventId and o.userId = :userId order by o.orderId desc")
	java.util.List<org.elide.events.domain.sales.OrderView> findViewsOfUser(
			@org.springframework.data.repository.query.Param("userId") Integer userId);

	List<Order> findByHoldId(Integer holdId);

	List<Order> findByEventId(Integer eventId);

	List<Order> findByEventIdAndStatus(Integer eventId, OrderStatus status);

	List<Order> findByUserId(Integer userId);

	/** Scalar lookup (nothing is loaded): the event of an order, or null. Used to lock the event before touching the order. */
	@Query("select o.eventId from SalesOrder o where o.orderId = :orderId")
	Integer findEventIdByOrderId(@Param("orderId") Integer orderId);

	@org.springframework.data.jpa.repository.Query("select new org.elide.events.domain.sales.SaleView(o.orderId, e.title, u.firstName, u.lastName, "
			+ "(select count(t) from Ticket t where t.orderId = o.orderId), o.total, o.currency, o.createdAt) "
			+ "from SalesOrder o, Event e, UserAccount u where e.eventId = o.eventId and u.userId = o.userId "
			+ "and e.organizerId = :organizerId and o.status = :paid order by o.orderId desc")
	java.util.List<org.elide.events.domain.sales.SaleView> findSales(
			@org.springframework.data.repository.query.Param("organizerId") Integer organizerId,
			@org.springframework.data.repository.query.Param("paid") org.elide.events.domain.sales.OrderStatus paid);
}
