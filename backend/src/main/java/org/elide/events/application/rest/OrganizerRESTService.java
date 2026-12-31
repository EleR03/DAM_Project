package org.elide.events.application.rest;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import org.elide.events.security.AccessGuard;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.elide.events.domain.event.EventStatView;
import org.elide.events.domain.event.SeatStatus;
import org.elide.events.domain.sales.AttendeeView;
import org.elide.events.domain.services.IEventRepository;
import org.elide.events.domain.services.ITicketRepository;

/* Statistics of the organizer: all events, then one event in detail. */
@RestController
@RequestMapping("/rest/organizer")
public class OrganizerRESTService {
	@Autowired private IEventRepository events;
	@Autowired private ITicketRepository tickets;
	@Autowired private AccessGuard guard;
	@Autowired private org.elide.events.domain.services.IOrderRepository orders;

	/** Completed (paid) orders of my events. */
	@GetMapping("/sales")
	public List<org.elide.events.domain.sales.SaleView> sales() {
		return orders.findSales(guard.current().getId(), org.elide.events.domain.sales.OrderStatus.PAID);
	}

	@GetMapping("/statistics")
	public List<EventStatView> statistics() {
		return events.findStats(false, guard.current().getId(), SeatStatus.SOLD);
	}

	@GetMapping("/events/{id}/attendees")
	public List<AttendeeView> attendees(@PathVariable("id") Integer id) {
		guard.requireEventOwner(id);
		return tickets.findAttendees(id);
	}
}
