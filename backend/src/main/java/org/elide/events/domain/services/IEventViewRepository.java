package org.elide.events.domain.services;

import java.util.List;
import java.util.Optional;

import org.elide.events.domain.participant.EventView;
import org.elide.events.domain.event.EventCardView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IEventViewRepository extends IEntityRepository<EventView> {
	Optional<EventView> findByUserIdAndEventId(Integer userId, Integer eventId);

	List<EventView> findByUserId(Integer userId);

	@Query("select new org.elide.events.domain.event.EventCardView(e.eventId, e.title, e.category, e.startAt, e.status, v.lastViewedAt, v.viewCount) from EventView v, Event e where e.eventId = v.eventId and v.userId = :userId order by v.lastViewedAt desc")
	List<EventCardView> findHistory(@Param("userId") Integer userId);
}
