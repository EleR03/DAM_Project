package org.elide.events.application.rest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;

import org.elide.events.domain.event.EventSalesView;
import org.elide.events.domain.sales.TicketValidationView;
import org.elide.events.domain.services.IEventTicketingBusinessWorkflowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/* REST.API for IEventTicketingBusinessWorkflowService
 * based on DTO-Java-Basic-Types (ids, text, numbers, dates) and Domain Entity Views
 * REST.URL-Base http://localhost:8088/elide/rest/service/workflow
 *
 * No @Transactional here: every workflow step is already ONE transaction (ITransactionManager), and the steps that
 * commit first and report the failure afterwards (startPayment, createOrder, confirmPayment) must not be wrapped in
 * an outer transaction that would roll the commit back when the exception is thrown.
 */
@RestController
@RequestMapping("/rest/service/workflow") // REST.RPC Style
public class EventTicketingWorkflowRESTService {
	private static Logger logger = Logger.getLogger(EventTicketingWorkflowRESTService.class.getName());

	@Autowired @Qualifier("EventTicketingBusinessWorkflowServiceFacade")
	private IEventTicketingBusinessWorkflowService workflow;

	@Autowired private org.elide.events.security.AccessGuard guard;

	@Autowired private org.elide.events.domain.services.IAuditService audit;

	@Autowired private org.elide.events.domain.services.IHallRepository halls;
	@Autowired private org.elide.events.domain.services.INotificationService notificationService;
	@Autowired private org.elide.events.domain.services.ISubscriptionService subscriptionService;
	@Autowired private org.elide.events.domain.services.IUserAccountRepository users;
	@Autowired private org.elide.events.infrastructure.ITransactionManager transactionManager;
	@Autowired private org.elide.events.domain.services.IEventRepository events;

	// (0) Administrator approves the organizer account
	@PostMapping(path = "/approveOrganizer", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public Integer approveOrganizer(
			@RequestParam("organizerId") Integer organizerId) {
		logger.info(">>> Start Procesing: approveOrganizer /" + organizerId);
		Integer approved = workflow.approveOrganizer(guard.current().getId(), organizerId);
		audit.record(guard.current().getId(), "ORGANIZER_APPROVED", "userId=" + organizerId);
		notificationService.send(organizerId, "Your organizer account was approved.", "/profile", null);
		return approved;
	}

	// (1) Organizer creates a DRAFT event for a hall
	@PostMapping(path = "/createDraftEvent", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public Integer createDraftEvent(
			@RequestParam("hallId") Integer hallId,
			@RequestParam("title") String title,
			@RequestParam("startAt") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startAt,
			@RequestParam("endAt") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endAt,
			@RequestParam("basePrice") BigDecimal basePrice) {
		org.elide.events.domain.venue.Hall hall = halls.getByIdOrNull(hallId);
		if (hall != null && hall.isRemoved())
			throw new org.elide.events.domain.services.BusinessRuleViolationException("This hall was deleted");
		Integer organizerId = guard.current().getId();
		logger.info(">>> Start Procesing: createDraftEvent /" + organizerId + "/" + hallId + "/" + title);
		Integer id = workflow.createDraftEvent(organizerId, hallId, title, startAt, endAt, basePrice);
		logger.info(">>> End Procesing: createDraftEvent: " + id);
		return id;
	}

	// (2) Organizer publishes the event
	@PostMapping(path = "/publishEvent", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public Integer publishEvent(@RequestParam("eventId") Integer eventId) {
		guard.requireEventOwner(eventId);
		logger.info(">>> Start Procesing: publishEvent /" + eventId);
		if (events.getByIdOrNull(eventId).getHall().isRemoved())
			throw new org.elide.events.domain.services.BusinessRuleViolationException("This hall was deleted");
		// the organizer row is locked, so two publications cannot both use the free trial
		Integer organizerId = events.getByIdOrNull(eventId).getOrganizerId();
		Integer published = transactionManager.inTransaction(() -> {
			users.getByIdForUpdate(organizerId);
			subscriptionService.checkCanPublish(organizerId);
			return workflow.publishEvent(eventId);
		});
		notificationService.eventPublished(published);
		return published;
	}

	// (2) reduce the capacity of a ticket category: number of blocked seats
	@PostMapping(path = "/reduceCategoryCapacity", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public Integer reduceCategoryCapacity(
			@RequestParam("eventId") Integer eventId,
			@RequestParam("ticketTypeName") String ticketTypeName,
			@RequestParam("newCapacity") int newCapacity) {
		guard.requireEventOwner(eventId);
		logger.info(">>> Start Procesing: reduceCategoryCapacity /" + eventId + "/" + ticketTypeName + "/" + newCapacity);
		return workflow.reduceCategoryCapacity(eventId, ticketTypeName, newCapacity);
	}

	// (2) reschedule
	@PostMapping(path = "/rescheduleEvent", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public Integer rescheduleEvent(
			@RequestParam("eventId") Integer eventId,
			@RequestParam("newStartAt") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime newStartAt,
			@RequestParam("newEndAt") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime newEndAt) {
		guard.requireEventOwner(eventId);
		logger.info(">>> Start Procesing: rescheduleEvent /" + eventId);
		return workflow.rescheduleEvent(eventId, newStartAt, newEndAt);
	}

	// (2) operational cancellation: ids of the PAID orders to refund
	@PostMapping(path = "/cancelEvent", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public List<Integer> cancelEvent(@RequestParam("eventId") Integer eventId) {
		guard.requireEventOwner(eventId);
		logger.info(">>> Start Procesing: cancelEvent /" + eventId);
		return workflow.cancelEvent(eventId);
	}

	// (3) Participant holds seats for 10 minutes: holdId
	@PostMapping(path = "/holdSeats", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public Integer holdSeats(
			@RequestParam("eventId") Integer eventId,
			@RequestParam("eventSeatIds") List<Integer> eventSeatIds) {
		Integer userId = guard.current().getId();
		logger.info(">>> Start Procesing: holdSeats /" + userId + "/" + eventId + "/" + eventSeatIds);
		Integer holdId = workflow.holdSeats(userId, eventId, eventSeatIds);
		logger.info(">>> End Procesing: holdSeats: " + holdId);
		return holdId;
	}

	// (4) checkout: orderId
	@PostMapping(path = "/createOrder", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public Integer createOrder(@RequestParam("holdId") Integer holdId) {
		guard.requireHoldOwner(holdId);
		logger.info(">>> Start Procesing: createOrder /" + holdId);
		return workflow.createOrder(holdId);
	}

	// (5) the payment layer asks permission before charging the card
	@PostMapping(path = "/startPayment", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public Integer startPayment(@RequestParam("orderId") Integer orderId) {
		guard.requireOrderOwner(orderId);
		logger.info(">>> Start Procesing: startPayment /" + orderId);
		return workflow.startPayment(orderId);
	}

	// (5) payment success: ids of the issued tickets
	@PostMapping(path = "/confirmPayment", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public List<Integer> confirmPayment(@RequestParam("orderId") Integer orderId) {
		logger.info(">>> Start Procesing: confirmPayment /" + orderId);
		List<Integer> tickets = workflow.confirmPayment(orderId);
		notificationService.ticketsSold(orderId);
		return tickets;
	}

	// (5) payment failure
	@PostMapping(path = "/failPayment", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public Integer failPayment(@RequestParam("orderId") Integer orderId) {
		guard.requireOrderOwner(orderId);
		logger.info(">>> Start Procesing: failPayment /" + orderId);
		return workflow.failPayment(orderId);
	}

	// (6) periodic job: number of expired holds
	@PostMapping(path = "/expireHolds", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public Integer expireHolds() {
		logger.info(">>> Start Procesing: expireHolds");
		return workflow.expireHolds(LocalDateTime.now());
	}

	// (7) Organizer scans the QR code at the entrance: TicketValidationView
	@PostMapping(path = "/validateTicket", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public TicketValidationView validateTicket(
			@RequestParam("qrToken") String qrToken,
			@RequestParam("eventId") Integer eventId) {
		guard.requireEventOwner(eventId);
		logger.info(">>> Start Procesing: validateTicket /" + eventId);
		return workflow.validateTicket(qrToken, eventId);
	}

	// (8) Organizer sales report: EventSalesView
	@GetMapping(path = "/getEventSalesReport/{eventId}", produces = MediaType.APPLICATION_JSON_VALUE)
	@ResponseBody
	public EventSalesView getEventSalesReport(@PathVariable("eventId") Integer eventId) {
		guard.requireEventOwner(eventId);
		logger.info(">>> Start Procesing: getEventSalesReport /" + eventId);
		return workflow.getEventSalesReport(eventId);
	}
}


/* REST.RPC API (all calls need "Authorization: Bearer <accessToken>")
 *  POST http://localhost:8088/elide/rest/service/workflow/approveOrganizer?organizerId=2
 *  POST http://localhost:8088/elide/rest/service/workflow/createDraftEvent?hallId=3&title=Concert&startAt=2027-01-15T19:00:00&endAt=2027-01-15T22:00:00&basePrice=100.00
 *  POST http://localhost:8088/elide/rest/service/workflow/publishEvent?eventId=4
 *  POST http://localhost:8088/elide/rest/service/workflow/reduceCategoryCapacity?eventId=4&ticketTypeName=VIP&newCapacity=10
 *  POST http://localhost:8088/elide/rest/service/workflow/rescheduleEvent?eventId=4&newStartAt=2027-01-16T19:00:00&newEndAt=2027-01-16T22:00:00
 *  POST http://localhost:8088/elide/rest/service/workflow/cancelEvent?eventId=4
 *  POST http://localhost:8088/elide/rest/service/workflow/holdSeats?eventId=4&eventSeatIds=10,11,12
 *  POST http://localhost:8088/elide/rest/service/workflow/createOrder?holdId=6
 *  POST http://localhost:8088/elide/rest/service/workflow/startPayment?orderId=7
 *  POST http://localhost:8088/elide/rest/service/workflow/confirmPayment?orderId=7
 *  POST http://localhost:8088/elide/rest/service/workflow/failPayment?orderId=7
 *  POST http://localhost:8088/elide/rest/service/workflow/expireHolds
 *  POST http://localhost:8088/elide/rest/service/workflow/validateTicket?qrToken={qrToken}&eventId=4
 *  GET  http://localhost:8088/elide/rest/service/workflow/getEventSalesReport/4
 */
