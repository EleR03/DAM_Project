package org.elide.events.domain.services;

import java.util.List;

import javax.persistence.LockModeType;

import org.elide.events.domain.sales.Ticket;
import org.elide.events.domain.sales.TicketView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ITicketRepository extends IEntityRepository<Ticket> {
	Ticket findByQrToken(String qrToken);

	/**
	 * Ticket with this QR token, row locked (SELECT ... FOR UPDATE) until the end of the running transaction: concurrent
	 * scans of the same ticket are serialized by the database, so only the first one can turn it into USED.
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select t from Ticket t where t.qrToken = :qrToken")
	Ticket findByQrTokenForUpdate(@Param("qrToken") String qrToken);

	@Query(value = "select new org.elide.events.domain.sales.TicketView(t.ticketId, t.qrToken, e.eventId, e.title) "
			+ "from Ticket t, Event e "
			+ "where e.eventId = t.eventId and t.userId = :userId order by e.startAt desc, t.ticketId",
			countQuery = "select count(t) from Ticket t where t.userId = :userId")
	Page<TicketView> findViewsOfUser(@Param("userId") Integer userId, Pageable pageable);

	@Query("select new org.elide.events.domain.sales.AttendeeView(t.seatLabel, t.ticketTypeName, t.status, u.firstName, u.lastName, u.email) "
			+ "from Ticket t, UserAccount u where u.userId = t.userId and t.eventId = :eventId order by t.seatLabel")
	List<org.elide.events.domain.sales.AttendeeView> findAttendees(@Param("eventId") Integer eventId);

	List<Ticket> findByEventId(Integer eventId);

	List<Ticket> findByOrderId(Integer orderId);
}
