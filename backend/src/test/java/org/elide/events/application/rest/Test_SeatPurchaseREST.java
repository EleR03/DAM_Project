package org.elide.events.application.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.elide.events.ElideEventsApplication;
import org.elide.events.domain.identity.AccountStatus;
import org.elide.events.domain.identity.UserAccount;
import org.elide.events.domain.identity.UserRole;
import org.elide.events.domain.services.IUserAccountRepository;
import org.elide.events.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.client.RestTemplate;

/** Hall from model -> draft -> publish -> programme -> seat map -> hold -> order -> payment -> ticket. */
@SpringBootTest(classes = ElideEventsApplication.class, webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
public class Test_SeatPurchaseREST {
	private static final String URL = "http://localhost:8088/elide/rest";
	private final RestTemplate restTemplate = new RestTemplate();
	@Autowired private IUserAccountRepository users;
	@Autowired private JwtService jwt;

	private <T> T call(Integer userId, HttpMethod method, String path, Object body, Class<T> type) {
		HttpHeaders headers = new HttpHeaders();
		headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + jwt.issue(userId));
		return restTemplate.exchange(URL + path, method, new HttpEntity<>(body, headers), type).getBody();
	}

	private Integer user(UserRole role) {
		UserAccount user = new UserAccount(null, role + "" + System.nanoTime() + "@elide.test", "Ana", "Pop", role);
		user.setStatus(AccountStatus.ACTIVE);
		return users.add(user).getUserId();
	}

	@Test
	@SuppressWarnings("unchecked")
	public void participantBuysAVipSeat() {
		Integer organizer = user(UserRole.ORGANIZER);
		Integer participant = user(UserRole.PARTICIPANT);
		String title = "Film " + System.nanoTime();

		Map<String, Object> hall = call(organizer, HttpMethod.POST, "/data/halls",
				Map.of("venueName", "Cinema Test", "city", "Iasi", "hallName", "Sala 1", "model", "SMALL"), Map.class);
		assertEquals(60, hall.get("capacity"));
		String start = LocalDateTime.now().plusDays(3).withNano(0).toString();
		String end = LocalDateTime.now().plusDays(3).plusHours(2).withNano(0).toString();
		Integer eventId = call(organizer, HttpMethod.POST, "/service/workflow/createDraftEvent?hallId=" + hall.get("hallId")
				+ "&title=" + title + "&startAt=" + start + "&endAt=" + end + "&basePrice=30", null, Integer.class);
		call(organizer, HttpMethod.POST, "/service/workflow/publishEvent?eventId=" + eventId, null, Integer.class);

		Map<String, Object> programme = restTemplate.getForObject(URL + "/data/showtimes?text={t}", Map.class, title);
		assertEquals(1, ((List<?>) programme.get("items")).size());
		Map<String, Object> map = restTemplate.getForObject(URL + "/data/events/" + eventId + "/seatmap", Map.class);
		Map<String, Object> vip = ((List<Map<String, Object>>) map.get("seats")).stream()
				.filter(s -> "VIP".equals(s.get("type"))).findFirst().orElseThrow();

		Integer holdId = call(participant, HttpMethod.POST, "/service/workflow/holdSeats?eventId=" + eventId
				+ "&eventSeatIds=" + vip.get("eventSeatId"), null, Integer.class);
		Integer orderId = call(participant, HttpMethod.POST, "/service/workflow/createOrder?holdId=" + holdId, null,
				Integer.class);
		call(participant, HttpMethod.POST, "/service/checkout/simulatePayment?orderId=" + orderId, null, List.class);
		Map<String, Object> tickets = call(participant, HttpMethod.GET, "/data/tickets", null, Map.class);
		assertEquals(1, ((List<?>) tickets.get("items")).size());
	}
}
