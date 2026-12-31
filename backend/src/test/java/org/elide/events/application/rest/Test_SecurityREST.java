package org.elide.events.application.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.elide.events.ElideEventsApplication;
import org.elide.events.domain.services.IUserAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = ElideEventsApplication.class, webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
public class Test_SecurityREST {
	private static final String URL = "http://localhost:8088/elide/rest";
	private final HttpClient client = HttpClient.newHttpClient();
	@Autowired private IUserAccountRepository users;

	private HttpResponse<String> call(String method, String path, String json, String... headers) throws Exception {
		HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(URL + path))
				.method(method, json == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(json))
				.header("Content-Type", "application/json");
		if (headers.length > 0)
			request.headers(headers);
		return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
	}

	private static String account(String email, String role) {
		return "{\"email\":\"" + email + "\",\"firstName\":\"Ana\",\"lastName\":\"Pop\",\"password\":\"Parola#123\",\"role\":\"" + role + "\"}";
	}

	private static String login(String email, String password) {
		return "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
	}

	@Test
	public void passwordIsHashedAndRolesAreEnforced() throws Exception {
		String email = "sec" + System.nanoTime() + "@elide.test";
		assertEquals(201, call("POST", "/auth/register", account(email, "PARTICIPANT")).statusCode());
		assertTrue(users.findByEmail(email).get(0).getPasswordHash().startsWith("$2"));
		assertEquals(403, call("POST", "/auth/register", account("x" + email, "ADMINISTRATOR")).statusCode());

		HttpResponse<String> session = call("POST", "/auth/login", login(email, "Parola#123"));
		assertEquals(200, session.statusCode());
		String token = session.body().replaceAll(".*\"accessToken\":\"([^\"]+)\".*", "$1");

		assertEquals(401, call("GET", "/auth/me", null).statusCode());
		assertEquals(200, call("GET", "/auth/me", null, "Authorization", "Bearer " + token).statusCode());
		assertEquals(403, call("GET", "/admin/organizers/pending", null, "Authorization", "Bearer " + token).statusCode());
	}

	@Test
	public void refreshTokenIsRotated() throws Exception {
		String email = "rot" + System.nanoTime() + "@elide.test";
		call("POST", "/auth/register", account(email, "PARTICIPANT"));
		String setCookie = call("POST", "/auth/login", login(email, "Parola#123")).headers().firstValue("set-cookie").orElseThrow();
		assertTrue(setCookie.contains("HttpOnly") && setCookie.contains("SameSite=Strict"));
		String cookie = setCookie.split(";")[0];

		HttpResponse<String> first = call("POST", "/auth/refresh", null, "Cookie", cookie);
		assertEquals(200, first.statusCode());
		assertNotEquals(cookie, first.headers().firstValue("set-cookie").orElseThrow().split(";")[0]);
		assertEquals(401, call("POST", "/auth/refresh", null, "Cookie", cookie).statusCode());
	}

	@Test
	public void repeatedFailedLoginsAreLimited() throws Exception {
		String body = login("nobody" + System.nanoTime() + "@elide.test", "Wrong#123");
		for (int i = 0; i < 5; i++)
			assertEquals(401, call("POST", "/auth/login", body).statusCode());
		assertEquals(429, call("POST", "/auth/login", body).statusCode());
	}
}
