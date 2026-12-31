package org.elide.events.domain.services;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.logging.Logger;

import org.elide.events.domain.event.Event;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("EventDTOFactory")
public class EventDTOFactory implements IEventDTOFactory {
	private static Logger logger = Logger.getLogger(EventDTOFactory.class.getName());

	@Autowired private ISummarizingEventDomainService summarizingService;

	// Default constructor
	public EventDTOFactory() {
		logger.info(">>> BEAN: EventDTOFactory instantiated!");
	}

	/* DTO Event Logic: root fields + computed counters, without ticket types and seats */
	@Override
	public Event toDTO(Event event) {
		Event eventDTO = new Event(event.getEventId(), event.getOrganizerId(), event.getTitle(),
				event.getStartAt(), event.getEndAt(), event.getBasePrice(), event.getHall());
		eventDTO.setDescription(event.getDescription());
		eventDTO.setStatus(event.getStatus());
		eventDTO.setCategory(event.getCategory());
		eventDTO.setAbout(event.getAbout());
		eventDTO.setPublishedAt(event.getPublishedAt());
		eventDTO.setCurrency(event.getCurrency());
		summarizingService.computingOccupancy(event);
		eventDTO.setAvailableCount(event.getAvailableCount());
		eventDTO.setHeldCount(event.getHeldCount());
		eventDTO.setSoldCount(event.getSoldCount());
		eventDTO.setBlockedCount(event.getBlockedCount());
		eventDTO.setOccupancyRate(event.getOccupancyRate());
		return eventDTO;
	}

	@Override
	public List<Event> toDTOList(Collection<Event> events) {
		List<Event> eventDTOList = new ArrayList<>();
		for (Event e : events)
			eventDTOList.add(toDTO(e));
		return eventDTOList;
	}
}
