package org.elide.events.application.rest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.elide.events.domain.event.Event;
import org.elide.events.domain.event.EventCategory;
import org.elide.events.domain.event.VenuePinView;
import org.springframework.format.annotation.DateTimeFormat;
import org.elide.events.domain.event.EventSeat;
import org.elide.events.domain.event.EventStatus;
import org.elide.events.domain.event.SeatStatus;
import org.elide.events.domain.event.ShowtimeView;
import org.elide.events.domain.services.IEventRepository;
import org.elide.events.domain.venue.Hall;
import org.elide.events.domain.venue.Seat;
import org.elide.events.security.AccessGuard;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/* Public programme (paged) and seat map of one show. */
@RestController
@RequestMapping("/rest/data")
public class ShowtimeRESTService {
	@Autowired private IEventRepository eventRepository;
	@Autowired private AccessGuard guard;
	@Autowired private org.elide.events.domain.services.IFavoriteRepository favorites;

	@GetMapping("/showtimes")
	public Map<String, Object> showtimes(
			@RequestParam(name = "text", defaultValue = "") String text,
			@RequestParam(name = "city", defaultValue = "") String city,
			@RequestParam(name = "category", required = false) EventCategory category,
			@RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
			@RequestParam(name = "minPrice", required = false) BigDecimal minPrice,
			@RequestParam(name = "maxPrice", required = false) BigDecimal maxPrice,
			@RequestParam(name = "venue", defaultValue = "") String venue,
			@RequestParam(name = "page", defaultValue = "0") int page,
			@RequestParam(name = "size", defaultValue = "20") int size) {
		LocalDateTime now = LocalDateTime.now();
		LocalDateTime from = date != null && date.atStartOfDay().isAfter(now) ? date.atStartOfDay() : now;
		LocalDateTime to = date != null ? date.plusDays(1).atStartOfDay() : now.plusYears(10);
		Page<ShowtimeView> result = eventRepository.findShowtimes(EventStatus.PUBLISHED, SeatStatus.AVAILABLE, from, to,
				minPrice == null ? BigDecimal.ZERO : minPrice,
				maxPrice == null ? new BigDecimal("1000000") : maxPrice, like(venue),
				category == null ? Arrays.asList(EventCategory.values()) : List.of(category), like(text), like(city),
				PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50)));
		return Map.of("items", result.getContent(), "page", result.getNumber(), "totalPages", result.getTotalPages());
	}

	@GetMapping("/showtimes/locations")
	public List<org.elide.events.domain.event.LocationView> locations() {
		return eventRepository.findLocations(EventStatus.PUBLISHED, LocalDateTime.now());
	}

	@GetMapping("/showtimes/pins")
	public List<VenuePinView> pins() {
		return eventRepository.findPins(EventStatus.PUBLISHED, LocalDateTime.now());
	}

	@GetMapping("/events/{id}/seatmap")
	public Map<String, Object> seatMap(@PathVariable("id") Integer id) {
		Event event = eventRepository.getByIdOrNull(id);
		if (event == null || (event.getStatus() == EventStatus.DRAFT && !guard.ownsOrAdmin(event.getOrganizerId())))
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found: " + id);
		Hall hall = event.getHall();
		Map<Integer, Seat> physical = hall.getSeats().stream()
				.collect(Collectors.toMap(Seat::getSeatId, Function.identity()));
		List<Map<String, Object>> seats = event.getEventSeats().stream().map(s -> view(s, physical.get(s.getSeatId())))
				.collect(Collectors.toList());
		Map<String, Object> map = new LinkedHashMap<>();
		map.put("eventId", event.getEventId());
		map.put("title", event.getTitle());
		map.put("startAt", event.getStartAt());
		map.put("status", event.getStatus());
		map.put("currency", event.getCurrency());
		map.put("hallName", hall.getName());
		map.put("venueName", hall.getVenue().getName());
		map.put("city", hall.getVenue().getCity());
		map.put("aisles", hall.getModel() == null ? List.of() : hall.getModel().getAisles());
		map.put("seats", seats);
		map.put("category", event.getCategory());
		map.put("about", event.getAbout());
		map.put("favorite", guard.current() != null
				&& favorites.findByUserIdAndEventId(guard.current().getId(), id).isPresent());
		return map;
	}

	/* no hold ids, no user data: only what the map needs */
	private Map<String, Object> view(EventSeat seat, Seat physical) {
		return Map.of("eventSeatId", seat.getEventSeatId(), "row", seat.getRowLabel(), "label", seat.getLabel(),
				"number", physical.getSeatNumber(), "type", physical.getSeatType(), "status", seat.getStatus(),
				"price", seat.getPrice());
	}

	private static String like(String value) {
		return "%" + value.trim().toLowerCase(Locale.ROOT) + "%";
	}
}
