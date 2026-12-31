package org.elide.events.application.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import org.elide.events.ElideEventsApplication;
import org.elide.events.domain.event.Event;
import org.elide.events.domain.event.EventSalesView;
import org.elide.events.domain.identity.AccountStatus;
import org.elide.events.domain.identity.UserAccount;
import org.elide.events.domain.identity.UserRole;
import org.elide.events.domain.sales.Ticket;
import org.elide.events.domain.sales.TicketScanResult;
import org.elide.events.domain.sales.TicketValidationView;
import org.elide.events.domain.services.IEventEntityFactory;
import org.elide.events.domain.services.IHallRepository;
import org.elide.events.domain.services.ITicketRepository;
import org.elide.events.domain.services.IUserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

// DEFINED_PORT: the application is started on server.port=8088 (application.properties) for the tests
@SpringBootTest(classes = ElideEventsApplication.class, webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@TestMethodOrder(OrderAnnotation.class)
public class Test_EventTicketingWorkflowRESTService {
	private static Logger logger = Logger.getLogger(Test_EventTicketingWorkflowRESTService.class.getName());
	//
	private static String serviceURL = "http://localhost:8088/elide/rest/service/workflow";
	private static String eventsURL = "http://localhost:8088/elide/rest/data/events";
	//
	private RestTemplate restTemplate = new RestTemplate();
	private HttpHeaders headers = new HttpHeaders();
	@Autowired private org.elide.events.security.JwtService jwt;

	/** The next calls are made as this user. */
	private void as(Integer userId) {
		headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + jwt.issue(userId));
	}

	// test data: created directly in the database
	@Autowired private IUserAccountRepository userRepository;
	@Autowired private IHallRepository hallRepository;
	@Autowired private ITicketRepository ticketRepository;
	@Autowired @Qualifier("EventEntityFactoryBase") private IEventEntityFactory factory;

	private static Integer adminId, organizerId, participantId, hallId, eventId, holdId, orderId;
	private static List<Integer> seatIds;
	private static String qrToken;

	@BeforeEach
	public void initHeaders() {
		headers.add(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
		headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
	}

	private UserAccount newUser(UserRole role, AccountStatus status) {
		UserAccount user = factory.buildUser(role.name().toLowerCase() + System.nanoTime() + "@elide.test", "Rest", role.name(), role);
		user.setStatus(status);
		return userRepository.add(user);
	}

	/** POST with the parameters in the query string (REST-RPC style) */
	private <T> T post(String operationAndParams, Map<String, Object> vars, Class<T> responseType) {
		return restTemplate.exchange(serviceURL + operationAndParams, HttpMethod.POST,
				new HttpEntity<>(headers), responseType, vars).getBody();
	}

	// POST /rest/service/workflow/approveOrganizer
	@Test @Order(1)
	public void test_approveOrganizer() {
		logger.info("DEBUG: Junit Spring REST TESTING: test_approveOrganizer ...");
		adminId = newUser(UserRole.ADMINISTRATOR, AccountStatus.ACTIVE).getUserId();
		organizerId = newUser(UserRole.ORGANIZER, AccountStatus.PENDING).getUserId();
		participantId = newUser(UserRole.PARTICIPANT, AccountStatus.ACTIVE).getUserId();
		hallId = hallRepository.add(factory.buildHall(factory.buildVenue("Palatul REST", "Iasi"), "Sala Workflow", 1, 6)).getHallId();

		as(adminId);
		Integer id = post("/approveOrganizer?organizerId={o}", Map.of("o", organizerId), Integer.class);

		assertEquals(organizerId, id, "Fail to approve Organizer!");
	}

	// POST /rest/service/workflow/createDraftEvent
	@Test @Order(2)
	public void test_createDraftEvent() {
		logger.info("DEBUG: Junit Spring REST TESTING: test_createDraftEvent ...");
		LocalDateTime start = LocalDateTime.now().plusDays(30).withNano(0);
		as(organizerId);
		eventId = post("/createDraftEvent?hallId={h}&title={t}&startAt={s}&endAt={e}&basePrice={p}",
				Map.of("h", hallId, "t", "Concert Workflow",
						"s", start.toString(), "e", start.plusHours(3).toString(), "p", "100.00"),
				Integer.class);

		assertTrue(eventId > 0, "Fail to create Event!");
	}

	// POST /rest/service/workflow/publishEvent
	@Test @Order(3)
	public void test_publishEvent() {
		as(organizerId);
		assertEquals(eventId, post("/publishEvent?eventId={e}", Map.of("e", eventId), Integer.class));

		Event event = restTemplate.exchange(eventsURL + "/" + eventId, HttpMethod.GET,
				new HttpEntity<>(headers), Event.class).getBody();
		seatIds = event.getEventSeats().stream().map(s -> s.getEventSeatId()).toList();
	}

	// POST /rest/service/workflow/holdSeats
	@Test @Order(4)
	public void test_holdSeats() {
		as(participantId);
		holdId = post("/holdSeats?eventId={e}&eventSeatIds={s}",
				Map.of("e", eventId, "s", seatIds.get(0) + "," + seatIds.get(1)), Integer.class);

		assertTrue(holdId > 0, "Fail to hold seats!");
	}

	@Test @Order(5)
	public void test_holdSameSeatIsConflict() {
		Integer otherUserId = newUser(UserRole.PARTICIPANT, AccountStatus.ACTIVE).getUserId();

		as(otherUserId);
		HttpClientErrorException ex = assertThrows(HttpClientErrorException.class, () ->
				post("/holdSeats?eventId={e}&eventSeatIds={s}",
						Map.of("e", eventId, "s", String.valueOf(seatIds.get(0))), Integer.class));

		assertEquals(409, ex.getStatusCode().value(), "SEAT_NO_LONGER_AVAILABLE must be HTTP 409!");
	}

	// POST /rest/service/workflow/createOrder, startPayment, confirmPayment
	@Test @Order(6)
	public void test_createOrderAndPay() {
		as(participantId);
		orderId = post("/createOrder?holdId={h}", Map.of("h", holdId), Integer.class);
		assertEquals(orderId, post("/startPayment?orderId={o}", Map.of("o", orderId), Integer.class));

		as(adminId); // confirmation is reserved to the payment layer
		List<Integer> ticketIds = restTemplate.exchange(serviceURL + "/confirmPayment?orderId={o}", HttpMethod.POST,
				new HttpEntity<>(headers), new ParameterizedTypeReference<List<Integer>>() {}, Map.of("o", orderId)).getBody();
		assertEquals(2, ticketIds.size(), "One ticket per paid seat!");

		Ticket ticket = ticketRepository.findByOrderId(orderId).get(0);
		qrToken = ticket.getQrToken();
		assertNotNull(qrToken);
	}

	// POST /rest/service/workflow/validateTicket
	@Test @Order(7)
	public void test_validateTicket() {
		as(organizerId);
		TicketValidationView first = post("/validateTicket?qrToken={q}&eventId={e}",
				Map.of("q", qrToken, "e", eventId), TicketValidationView.class);
		TicketValidationView second = post("/validateTicket?qrToken={q}&eventId={e}",
				Map.of("q", qrToken, "e", eventId), TicketValidationView.class);

		assertEquals(TicketScanResult.VALID, first.getResult());
		assertEquals(TicketScanResult.ALREADY_USED, second.getResult());
	}

	// GET /rest/service/workflow/getEventSalesReport/{eventId}
	@Test @Order(8)
	public void test_getEventSalesReport() {
		as(organizerId);
		EventSalesView view = restTemplate.exchange(serviceURL + "/getEventSalesReport/" + eventId, HttpMethod.GET,
				new HttpEntity<>(headers), EventSalesView.class).getBody();

		assertNotNull(view, "Fail to get EventSalesView!");
		assertEquals(2, view.getSoldSeats());
		assertEquals(1, view.getScannedTickets());
		logger.info(view.toString());
	}

	// POST /rest/service/workflow/cancelEvent
	@Test @Order(9)
	public void test_cancelEvent() {
		as(organizerId);
		List<Integer> refundOrderIds = restTemplate.exchange(serviceURL + "/cancelEvent?eventId={e}", HttpMethod.POST,
				new HttpEntity<>(headers), new ParameterizedTypeReference<List<Integer>>() {}, Map.of("e", eventId)).getBody();

		assertEquals(List.of(orderId), refundOrderIds, "The PAID order must be returned for refund!");
	}
}
