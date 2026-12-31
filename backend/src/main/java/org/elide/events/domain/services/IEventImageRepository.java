package org.elide.events.domain.services;

import java.util.List;
import java.util.Optional;

import org.elide.events.domain.event.EventImage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IEventImageRepository extends IEntityRepository<EventImage> {
	Optional<EventImage> findByEventId(Integer eventId);
}
