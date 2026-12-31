package org.elide.events.domain.services;

import java.util.Collection;
import java.util.List;

import org.elide.events.domain.event.Event;

/**
 * DTO factory: the DTO type is the Event entity annotated with @Json.
 * toDTO = the root without its components (collection resource); the full aggregate is serialized directly from the
 * entity, where @JsonManagedReference / @JsonBackReference break the root <-> component cycle.
 */
public interface IEventDTOFactory {

	Event toDTO(Event event);

	List<Event> toDTOList(Collection<Event> events);
}
