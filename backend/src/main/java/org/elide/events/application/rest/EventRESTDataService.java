package org.elide.events.application.rest;

import java.util.Collection;
import java.util.List;
import java.util.logging.Logger;

import org.elide.events.domain.event.Event;
import org.elide.events.domain.event.EventStatus;
import org.elide.events.domain.services.BusinessRuleViolationException;
import org.elide.events.domain.services.IEventDTOFactory;
import org.elide.events.domain.services.IEventRepository;
import org.elide.events.domain.services.IEventTicketingBusinessWorkflowService;
import org.elide.events.domain.services.ISummarizingEventDomainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/* REST.API for EventRepository
 * based on DTO-types-model from Entity Classes using DTOFactory
 * REST.URL-Base http://localhost:8088/elide/rest/data/events
 *
 * The Event aggregate is created/changed/removed through the business workflow (seats are built by the factory,
 * the domain rules are checked), not by saving the posted JSON directly.
 */
@RestController
@RequestMapping("/rest/data/events") // REST.Resource Style
public class EventRESTDataService {
	private static Logger logger = Logger.getLogger(EventRESTDataService.class.getName());

	@Autowired private IEventRepository eventRepository;
	@Autowired private IEventDTOFactory eventDTOFactory;
	@Autowired private ISummarizingEventDomainService summarizingService;

	@Autowired @Qualifier("EventTicketingBusinessWorkflowServiceFacade")
	private IEventTicketingBusinessWorkflowService workflow;

	@Autowired private org.elide.events.security.AccessGuard guard;

	/* http://localhost:8088/elide/rest/data/events?status=PUBLISHED | ?organizerId=1 | ?text=concert */
	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public Collection<Event> toCollection(
			@RequestParam(name = "status", required = false) EventStatus status,
			@RequestParam(name = "organizerId", required = false) Integer organizerId,
			@RequestParam(name = "text", required = false) String text) {
		logger.info("**** DEBUG SPRING-MVC-REST toCollection() >>> get All DTO events::");
		List<Event> events;
		if (text != null)
			events = eventRepository.findByTitleContaining(text);
		else if (status != null)
			events = eventRepository.findByStatus(status);
		else if (organizerId != null)
			events = eventRepository.findByOrganizerId(organizerId);
		else
			events = eventRepository.findAll();
		// drafts are visible only to their organizer and to administrators
		events = events.stream()
				.filter(e -> e.getStatus() != EventStatus.DRAFT || guard.ownsOrAdmin(e.getOrganizerId()))
				.collect(java.util.stream.Collectors.toList());
		return eventDTOFactory.toDTOList(events);
	}

	/* aggregate: event + ticketTypes + eventSeats (serialized with @JsonManagedReference / @JsonBackReference) */
	@GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public Event getById(@PathVariable("id") Integer id) {
		Event event = requireEvent(id);
		summarizingService.computingOccupancy(event);
		if (!guard.ownsOrAdmin(event.getOrganizerId())) {
			if (event.getStatus() == EventStatus.DRAFT)
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found: " + id);
			event.getEventSeats().forEach(seat -> seat.hideHolder()); // hold details are private
		}
		logger.info("**** DEBUG SPRING-MVC-REST getById(" + id + ") = " + event);
		return event;
	}

	/* Creates a DRAFT event: organizerId, hall.hallId, title, startAt, endAt, basePrice are read from the JSON */
	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseStatus(HttpStatus.CREATED)
	@ResponseBody
	public Event addIntoCollection(@RequestBody Event event) {
		logger.info("**** DEBUG SPRING-MVC-REST create DRAFT event POST: " + event);
		if (event.getHall() == null)
			throw new BusinessRuleViolationException("Hall is required!");
		Integer eventId = workflow.createDraftEvent(guard.current().getId(), event.getHall().getHallId(),
				event.getTitle(), event.getStartAt(), event.getEndAt(), event.getBasePrice());
		return getById(eventId);
	}

	/* Data removal: allowed only if no ticket was sold; otherwise POST /rest/service/workflow/cancelEvent */
	@DeleteMapping(value = "/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void remove(@PathVariable("id") Integer id) {
		logger.info("DEBUG: called SPRING-MVC-REST REMOVE - event: " + id);
		guard.requireEventOwner(id);
		workflow.deleteEvent(id);
	}

	private Event requireEvent(Integer id) {
		Event event = eventRepository.getByIdOrNull(id);
		if (event == null)
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found: " + id);
		return event;
	}
}
