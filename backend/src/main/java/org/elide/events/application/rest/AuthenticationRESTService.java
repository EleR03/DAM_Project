package org.elide.events.application.rest;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import org.elide.events.domain.identity.AccountStatus;
import org.elide.events.domain.identity.UserAccount;
import org.elide.events.domain.identity.UserRole;
import org.elide.events.domain.services.IAuthenticationService;
import org.elide.events.domain.services.IAuthorizationService;
import org.elide.events.domain.services.IUserAccountRepository;
import org.elide.events.security.AccessGuard;
import org.elide.events.security.RateLimiter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/rest")
public class AuthenticationRESTService {
	private static Logger logger = Logger.getLogger(AuthenticationRESTService.class.getName());
	private static final String COOKIE = "elide_refresh_token";
	private static final Duration LOGIN_WINDOW = Duration.ofMinutes(15);
	private static final Duration HOUR = Duration.ofHours(1);

	@Autowired private IAuthenticationService auth;
	@Autowired private IAuthorizationService authorization;
	@Autowired private RateLimiter limiter;
	@Autowired private AccessGuard guard;
	@Autowired private IUserAccountRepository users;

	public static class LoginRequest {
		@NotBlank @Email @Size(max = 254) public String email;
		@NotBlank @Size(max = 128) public String password;
		public UserRole role; // optional: the login screen the person used
	}

	public static class RegisterRequest {
		@NotBlank @Email @Size(max = 254) public String email;
		@NotBlank @Size(max = 80) public String firstName;
		@NotBlank @Size(max = 80) public String lastName;
		@NotBlank @Size(max = 128) public String password;
		@NotNull public UserRole role;
	}

	public static class ForgotRequest {
		@NotBlank @Email @Size(max = 254) public String email;
	}

	public static class ResetRequest {
		@NotBlank @Size(max = 100) public String token;
		@NotBlank @Size(max = 128) public String newPassword;
	}

	@GetMapping("/health")
	public Map<String, String> health() {
		return Map.of("status", "UP");
	}

	@PostMapping("/auth/register")
	@ResponseStatus(HttpStatus.CREATED)
	public Map<String, Object> register(@Valid @RequestBody RegisterRequest body, HttpServletRequest request) {
		logger.info(">>> Start Procesing: register");
		limiter.acquire("register:" + request.getRemoteAddr(), 10, HOUR);
		UserAccount user = auth.register(body.email, body.firstName, body.lastName, body.password, body.role);
		return Map.of("message", "Account created. Please log in.", "user", view(user));
	}

	@PostMapping("/auth/login")
	public Map<String, Object> login(@Valid @RequestBody LoginRequest body, HttpServletRequest request,
			HttpServletResponse response) {
		logger.info(">>> Start Procesing: login");
		String ip = request.getRemoteAddr();
		String key = "login:" + ip + ":" + IAuthenticationService.normalize(body.email);
		limiter.acquire("login-ip:" + ip, 30, LOGIN_WINDOW);
		limiter.acquire(key, 5, LOGIN_WINDOW);
		IAuthenticationService.Session session = auth.login(body.email, body.password, body.role);
		limiter.reset(key);
		return open(session, request, response);
	}

	@PostMapping("/auth/refresh")
	public Map<String, Object> refresh(@CookieValue(name = COOKIE, required = false) String token,
			HttpServletRequest request, HttpServletResponse response) {
		return open(auth.refresh(token), request, response);
	}

	@PostMapping("/auth/logout")
	public Map<String, String> logout(@CookieValue(name = COOKIE, required = false) String token,
			HttpServletRequest request, HttpServletResponse response) {
		auth.logout(token);
		setCookie(request, response, "", Duration.ZERO);
		return Map.of("message", "Logged out");
	}

	@GetMapping("/auth/me")
	public Map<String, Object> me() {
		return Map.of("user", view(users.getByIdOrNull(guard.current().getId())));
	}

	@PostMapping("/auth/forgot-password")
	public Map<String, String> forgot(@Valid @RequestBody ForgotRequest body, HttpServletRequest request) {
		limiter.acquire("forgot-ip:" + request.getRemoteAddr(), 10, HOUR);
		limiter.acquire("forgot:" + IAuthenticationService.normalize(body.email), 3, HOUR);
		auth.forgotPassword(body.email);
		return Map.of("message", "If an account exists for that email, a reset link has been sent.");
	}

	@PostMapping("/auth/reset-password")
	public Map<String, String> reset(@Valid @RequestBody ResetRequest body, HttpServletRequest request) {
		limiter.acquire("reset:" + request.getRemoteAddr(), 10, HOUR);
		auth.resetPassword(body.token, body.newPassword);
		return Map.of("message", "Password reset. You can log in now.");
	}

	/** Administrator only (see SecurityConfig). */
	@GetMapping("/admin/organizers/pending")
	public List<Map<String, Object>> pendingOrganizers() {
		return users.findByRole(UserRole.ORGANIZER).stream()
				.filter(u -> u.getStatus() == AccountStatus.PENDING).map(this::view).collect(Collectors.toList());
	}

	private Map<String, Object> open(IAuthenticationService.Session session, HttpServletRequest request,
			HttpServletResponse response) {
		setCookie(request, response, session.refreshToken, IAuthenticationService.REFRESH_TTL);
		return Map.of("accessToken", session.accessToken, "user", view(session.user));
	}

	/** HttpOnly: unreadable from JavaScript; Secure on HTTPS; sent only to the auth endpoints, same site only. */
	private void setCookie(HttpServletRequest request, HttpServletResponse response, String value, Duration age) {
		response.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from(COOKIE, value).httpOnly(true)
				.secure(request.isSecure()).sameSite("Strict").path(request.getContextPath() + "/rest/auth")
				.maxAge(age).build().toString());
	}

	/** The RBAC matrix (permission USER_MANAGE, see SecurityConfig). */
	@GetMapping("/admin/roles")
	public Map<UserRole, List<String>> roles() {
		return authorization.rolePermissionMatrix();
	}

	/** Explicit list of public fields (CNF07). */
	private Map<String, Object> view(UserAccount user) {
		Map<String, Object> view = new LinkedHashMap<>();
		view.put("id", user.getUserId());
		view.put("email", user.getEmail());
		view.put("firstName", user.getFirstName());
		view.put("lastName", user.getLastName());
		view.put("role", user.getRole());
		view.put("status", user.getStatus());
		view.put("phone", user.getPhone());
		view.put("permissions", authorization.permissionsOf(user.getRole()));
		return view;
	}
}
