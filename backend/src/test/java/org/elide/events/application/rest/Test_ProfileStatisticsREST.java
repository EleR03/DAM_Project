package org.elide.events.application.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;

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

/** Every read endpoint of profile, statistics, programme and administration answers (runs all the JPQL queries). */
@SpringBootTest(classes = ElideEventsApplication.class, webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
public class Test_ProfileStatisticsREST {
	private static final String URL = "http://localhost:8088/elide/rest";
	private final RestTemplate restTemplate = new RestTemplate();
	@Autowired private IUserAccountRepository users;
	@Autowired private JwtService jwt;

	private void ok(UserRole role, String... paths) {
		UserAccount user = new UserAccount(null, role + "" + System.nanoTime() + "@elide.test", "Ana", "Pop", role);
		user.setStatus(AccountStatus.ACTIVE);
		HttpHeaders headers = new HttpHeaders();
		headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + jwt.issue(users.add(user).getUserId()));
		for (String path : paths)
			assertEquals(200, restTemplate.exchange(URL + path, HttpMethod.GET, new HttpEntity<>(headers), String.class)
					.getStatusCodeValue(), path);
	}

	@Test
	public void participantPages() {
		ok(UserRole.PARTICIPANT, "/me/history", "/me/favorites", "/me/orders", "/me/organizer-request",
				"/data/showtimes?category=FILM&maxPrice=100&date=2030-01-01", "/data/showtimes/pins", "/data/showtimes/locations", "/data/showtimes?city=Iasi&venue=x&minPrice=1",
				"/me/subscriptions", "/me/notifications", "/data/tickets");
	}

	@Test
	public void organizerAndAdministratorPages() {
		ok(UserRole.ORGANIZER, "/organizer/statistics", "/organizer/sales", "/organizer/subscription", "/me/notifications");
		ok(UserRole.ADMINISTRATOR, "/admin/dashboard", "/admin/users", "/admin/users?role=PARTICIPANT&status=ACTIVE", "/admin/applications", "/admin/audit", "/admin/roles", "/admin/halls", "/admin/subscriptions");
	}
}
