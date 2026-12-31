package org.elide.events.domain.services;

import java.time.LocalDateTime;
import java.util.List;

import org.elide.events.domain.event.Event;
import org.elide.events.domain.event.EventStatus;
import org.elide.events.domain.event.SeatStatus;
import org.elide.events.domain.event.ShowtimeView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IEventRepository extends IEntityRepository<Event> {

	// Queryable named operations (derived from the method name)
	List<Event> findByStatus(EventStatus status);

	List<Event> findByOrganizerId(Integer organizerId);

	/** Paged programme (CNF12): one light row per show, the seat collections are not loaded. */
	@Query(value = "select new org.elide.events.domain.event.ShowtimeView(e.eventId, e.title, e.startAt, h.hallId, h.name, "
			+ "v.name, v.city, e.basePrice, e.currency, "
			+ "(select count(s) from EventSeat s where s.event = e and s.status = :freeStatus), e.category) "
			+ "from Event e join e.hall h join h.venue v where e.status = :status and e.startAt > :startsAfter and e.startAt < :startsBefore and e.basePrice >= :minPrice and e.basePrice <= :maxPrice and lower(v.name) like :venue and e.category in :categories and lower(e.title) like :title and lower(v.city) like :city order by e.title, e.startAt",
			countQuery = "select count(e) from Event e join e.hall h join h.venue v where e.status = :status and e.startAt > :startsAfter and e.startAt < :startsBefore and e.basePrice >= :minPrice and e.basePrice <= :maxPrice and lower(v.name) like :venue and e.category in :categories and lower(e.title) like :title and lower(v.city) like :city")
	Page<ShowtimeView> findShowtimes(@Param("status") EventStatus status, @Param("freeStatus") SeatStatus free,
			@Param("startsAfter") LocalDateTime from, @Param("startsBefore") LocalDateTime to, @Param("minPrice") java.math.BigDecimal minPrice, @Param("maxPrice") java.math.BigDecimal maxPrice,
			@Param("venue") String venue,
			@Param("categories") List<org.elide.events.domain.event.EventCategory> categories,
			@Param("title") String title, @Param("city") String city, Pageable pageable);

	/** Figures per event: of one organizer, or of all of them when all = true. */
	@Query("select new org.elide.events.domain.event.EventStatView(e.eventId, e.title, e.category, e.status, e.startAt, "
			+ "(select count(a) from EventSeat a where a.event = e), "
			+ "(select count(b) from EventSeat b where b.event = e and b.status = :soldStatus), "
			+ "(select sum(c.price) from EventSeat c where c.event = e and c.status = :soldStatus)) "
			+ "from Event e where (:everyone = true or e.organizerId = :organizerId) order by e.startAt desc")
	List<org.elide.events.domain.event.EventStatView> findStats(@Param("everyone") boolean all,
			@Param("organizerId") Integer organizerId, @Param("soldStatus") SeatStatus sold);

	@Query("select new org.elide.events.domain.event.VenuePinView(e.eventId, e.title, e.startAt, v.name, v.city, v.latitude, v.longitude, e.category) "
			+ "from Event e join e.hall h join h.venue v where e.status = :status and e.startAt > :now and v.latitude is not null order by e.startAt")
	List<org.elide.events.domain.event.VenuePinView> findPins(@Param("status") EventStatus status, @Param("now") LocalDateTime now);

	@Query("select count(e) from Event e join e.hall h where h.hallId = :hallId and e.status = :status and e.startAt > :now")
	long countUpcomingInHall(@Param("hallId") Integer hallId, @Param("status") EventStatus status, @Param("now") LocalDateTime now);

	@Query("select distinct new org.elide.events.domain.event.LocationView(v.city, v.name) from Event e join e.hall h join h.venue v "
			+ "where e.status = :status and e.startAt > :now")
	List<org.elide.events.domain.event.LocationView> findLocations(@Param("status") EventStatus status, @Param("now") LocalDateTime now);

	@org.springframework.data.jpa.repository.Modifying
	@org.springframework.transaction.annotation.Transactional
	@Query("update Event e set e.category = :category where e.category is null")
	int fillMissingCategory(@Param("category") org.elide.events.domain.event.EventCategory category);

	// Queryable annotated operation: custom filter
	@Query("select e from Event e where lower(e.title) like lower(concat('%', :text, '%'))")
	List<Event> findByTitleContaining(@Param("text") String text);

	/**
	 * Locks the Event row (SELECT ... FOR UPDATE). Plain single-table native query: PostgreSQL cannot lock the nullable
	 * side of the outer joins that loading the Event with its hall would add. Needs a running transaction.
	 */
	@Query(value = "select eventId from Event where eventId = :id for update", nativeQuery = true)
	Integer lockRowById(@Param("id") Integer id);

	/**
	 * The Event row is the lock of the whole aggregate (event + its seats): every operation that changes seat states
	 * locks it first, so concurrent transactions on the same event run one after another and no seat is sold or held
	 * twice. The aggregate is loaded after the lock was obtained, so it has the committed state.
	 */
	default Event getByIdForUpdate(Integer id) {
		if (id == null || lockRowById(id) == null)
			return null;
		return getByIdOrNull(id);
	}

	/** Events that left the draft state: the first one is the free trial. */
	long countByOrganizerIdAndStatusNot(Integer organizerId, org.elide.events.domain.event.EventStatus status);
}
