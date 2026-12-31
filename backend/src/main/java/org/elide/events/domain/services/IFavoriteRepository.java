package org.elide.events.domain.services;

import java.util.List;
import java.util.Optional;

import org.elide.events.domain.participant.Favorite;
import org.elide.events.domain.event.EventCardView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IFavoriteRepository extends IEntityRepository<Favorite> {
	Optional<Favorite> findByUserIdAndEventId(Integer userId, Integer eventId);

	List<Favorite> findByUserId(Integer userId);

	@Query("select new org.elide.events.domain.event.EventCardView(e.eventId, e.title, e.category, e.startAt, e.status, e.startAt, 0) from Favorite f, Event e where e.eventId = f.eventId and f.userId = :userId order by e.startAt")
	List<EventCardView> findCards(@Param("userId") Integer userId);
}
