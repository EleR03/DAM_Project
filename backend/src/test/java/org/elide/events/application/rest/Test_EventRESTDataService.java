package org.elide.events.application.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;

import org.elide.events.ElideEventsApplication;
import org.elide.events.domain.event.Event;
import org.elide.events.domain.event.EventStatus;
import org.elide.events.domain.identity.UserAccount;
import org.elide.events.domain.identity.UserRole;
import org.elide.events.domain.services.IEventEntityFactory;
import org.elide.events.domain.services.IHallRepository;
import org.elide.events.domain.services.IUserAccountRepository;
import org.elide.events.domain.venue.Hall;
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
public class Test_EventRESTDataService {
	private static Logger logger = Logger.getLogger(Test_EventRESTDataService.class.getName());
	//
	private static String serviceURL = "http://localhost:8088/elide/rest/data/events";
	//
	private RestTemplate restTemplate = new RestTemplate();
	private HttpHeaders headers = new HttpHeaders();
	@Autowired private org.elide.events.security.JwtService jwt;

	// test data: created directly in the database
	@Autowired private IUserAccountRepository userRepository;
	@Autowired private IHallRepository hallRepository;
	@Autowired @Qualifier("EventEntityFactoryBase") private IEventEntityFactory factory;

	private static Integer organizerId, hallId;
	private static Event event;

	@BeforeEach
	public void initHeaders() {
		if (organizerId != null)
			headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + jwt.issue(organizerId));
		headers.add(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
		headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
	}

	@Test @Order(1)
	public void test1_AddEvent() {
		logger.info("DEBUG: Junit Spring REST Template TESTING: test1_AddEvent ...");
		String rnd = String.valueOf(System.nanoTime());
		UserAccount organizer = userRepository.add(factory.buildUser("organizer" + rnd + "@elide.test", "Rest", "Organizer", UserRole.ORGANIZER));
		organizerId = organizer.getUserId();
		headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + jwt.issue(organizerId));
		hallId = hallRepository.add(factory.buildHall(factory.buildVenue("Palatul REST", "Iasi"), "Sala REST", 1, 4)).getHallId();

		LocalDateTime start = LocalDateTime.now().plusDays(30).withNano(0);
		Event newEvent = new Event(null, organizerId, "Concert REST " + rnd, start, start.plusHours(3),
				new BigDecimal("100.00"), new Hall(hallId, null, null));

		event = restTemplate.exchange(serviceURL, HttpMethod.POST,
				new HttpEntity<>(newEvent, headers), Event.class).getBody();

		assertNotNull(event.getEventId(), "Fail to create Event!");
		assertEquals(EventStatus.DRAFT, event.getStatus());
		assertEquals(4, event.getEventSeats().size(), "One EventSeat per hall seat!");
		assertEquals(4, event.getAvailableCount());
	}

	@Test @Order(2)
	public void test2_GetCollectionResource() {
		logger.info("DEBUG: Junit Spring REST Template TESTING: test2_GetCollectionResource ...");
		List<Event> events = restTemplate.exchange(serviceURL + "?status=DRAFT", HttpMethod.GET,
				new HttpEntity<>(headers), new ParameterizedTypeReference<List<Event>>() {}).getBody();

		Event dto = events.stream().filter(e -> e.getEventId().equals(event.getEventId())).findFirst().orElse(null);
		assertNotNull(dto, "The new event must be in the collection!");
		assertTrue(dto.getEventSeats().isEmpty(), "The collection holds DTO roots without seats!");
	}

	@Test @Order(3)
	public void test3_GetEventAggregate() {
		Event aggregate = restTemplate.exchange(serviceURL + "/" + event.getEventId(), HttpMethod.GET,
				new HttpEntity<>(headers), Event.class).getBody();

		assertEquals(4, aggregate.getEventSeats().size());
		assertEquals(1, aggregate.getTicketTypes().size());
	}

	@Test @Order(4)
	public void test4_DeleteEvent() {
		logger.info("DEBUG: Junit Spring REST Template TESTING: test4_DeleteEvent ...");
		restTemplate.exchange(serviceURL + "/" + event.getEventId(), HttpMethod.DELETE,
				new HttpEntity<>(headers), Void.class);

		HttpClientErrorException ex = assertThrows(HttpClientErrorException.class, () -> restTemplate.exchange(
				serviceURL + "/" + event.getEventId(), HttpMethod.GET, new HttpEntity<>(headers), Event.class));
		assertEquals(404, ex.getStatusCode().value());
	}
}
