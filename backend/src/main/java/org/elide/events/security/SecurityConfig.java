package org.elide.events.security;

import java.io.IOException;

import javax.servlet.http.HttpServletResponse;

import org.elide.events.domain.services.IAuthorizationService;
import org.elide.events.domain.services.IUserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/** Server-side RBAC (CNF01, CNF03). Ownership of a resource (CNF07) is checked by AccessGuard. */
@Configuration
public class SecurityConfig {
	private static final String WF = "/rest/service/workflow/";
	private static final String CHECKOUT = "/rest/service/checkout/";

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder(12);
	}

	/** Disables the default in-memory user that Spring Boot would otherwise create. */
	@Bean
	public UserDetailsService noDefaultUser() {
		return name -> {
			throw new UsernameNotFoundException(name);
		};
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http, JwtService jwt, IUserAccountRepository users,
			IAuthorizationService authorization,
			@Value("${security.require-https:false}") boolean requireHttps) throws Exception {
		// CSRF off: the API authenticates with a Bearer header; the refresh cookie is SameSite=Strict
		http.csrf().disable()
			.sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()
			.addFilterBefore(new JwtAuthenticationFilter(jwt, users, authorization), UsernamePasswordAuthenticationFilter.class)
			.exceptionHandling()
				.authenticationEntryPoint((req, res, e) -> write(res, 401, "Authentication required"))
				.accessDeniedHandler((req, res, e) -> write(res, 403, "Access denied")).and()
			.headers()
				.contentSecurityPolicy("default-src 'self'; style-src 'self' 'unsafe-inline' https://fonts.googleapis.com; "
						+ "font-src 'self' https://fonts.gstatic.com; img-src 'self' data: blob: https://tiles.openfreemap.org; "
						+ "connect-src 'self' https://tiles.openfreemap.org https://overpass-api.de https://overpass.kumi.systems https://nominatim.openstreetmap.org; worker-src 'self' blob:; frame-ancestors 'none'").and()
				.and()
			.authorizeHttpRequests(a -> a
				.antMatchers("/error", "/rest/health").permitAll()
				.antMatchers(HttpMethod.POST, "/rest/auth/register", "/rest/auth/login", "/rest/auth/refresh",
						"/rest/auth/logout", "/rest/auth/forgot-password", "/rest/auth/reset-password").permitAll()
				.antMatchers(HttpMethod.GET, "/rest/data/events", "/rest/data/events/*", "/rest/data/events/*/seatmap",
						"/rest/data/showtimes", "/rest/data/showtimes/pins",
						"/rest/data/showtimes/locations").permitAll()
				.antMatchers(HttpMethod.POST, "/rest/data/events").hasAuthority("EVENT_CREATE")
				.antMatchers(HttpMethod.DELETE, "/rest/data/events/*").hasAnyAuthority("EVENT_DELETE_OWN", "EVENT_MANAGE")
				.antMatchers("/rest/data/halls", "/rest/data/halls/**").hasAuthority("EVENT_CREATE")
				.antMatchers("/rest/admin/organizers/**", WF + "approveOrganizer").hasAuthority("ORGANIZER_APPROVE")
				.antMatchers("/rest/admin/roles", "/rest/admin/users", "/rest/admin/users/**").hasAuthority("USER_MANAGE")
				.antMatchers("/rest/admin/applications", "/rest/admin/applications/**").hasAuthority("ORGANIZER_APPROVE")
				.antMatchers("/rest/admin/dashboard").hasAuthority("REPORT_VIEW")
				.antMatchers("/rest/admin/audit").hasAuthority("AUDIT_VIEW")
				.antMatchers("/rest/admin/halls", "/rest/admin/halls/**").hasAuthority("EVENT_MANAGE")
				.antMatchers("/rest/admin/subscriptions", "/rest/admin/subscriptions/**").hasAuthority("SUBSCRIPTION_MANAGE")
				.antMatchers("/rest/admin/**").denyAll()
				.antMatchers("/rest/organizer/**").hasAuthority("EVENT_CREATE")
				// confirmPayment stays with the payment layer / administrator until the provider webhook exists
				.antMatchers(WF + "confirmPayment", WF + "expireHolds").hasAuthority("PAYMENT_CONFIRM")
				.antMatchers(WF + "createDraftEvent").hasAuthority("EVENT_CREATE")
				.antMatchers(WF + "holdSeats", CHECKOUT + "**").hasAuthority("TICKET_CREATE")
				.antMatchers(WF + "createOrder", WF + "startPayment", WF + "failPayment")
					.hasAnyAuthority("TICKET_CREATE", "PAYMENT_CONFIRM")
				.antMatchers(HttpMethod.GET, "/rest/data/orders/*", "/rest/data/tickets").hasAuthority("TICKET_VIEW_OWN")
				.antMatchers(WF + "publishEvent", WF + "reduceCategoryCapacity", WF + "rescheduleEvent", WF + "cancelEvent")
					.hasAnyAuthority("EVENT_UPDATE_OWN", "EVENT_MANAGE")
				.antMatchers(WF + "validateTicket").hasAnyAuthority("TICKET_VALIDATE", "EVENT_MANAGE")
				.antMatchers(WF + "getEventSalesReport/*").hasAnyAuthority("EVENT_REPORT_VIEW", "REPORT_VIEW")
				// favorites, history, followed categories and orders belong to buyers only
				.antMatchers("/rest/me/history", "/rest/me/history/**", "/rest/me/favorites", "/rest/me/favorites/**",
						"/rest/me/subscriptions").hasAuthority("EVENT_FAVORITE")
				.antMatchers("/rest/me/orders").hasAuthority("TICKET_CREATE")
				.antMatchers("/rest/**").authenticated()
				.anyRequest().permitAll()); // static files of the React application
		if (requireHttps) { // CNF04
			http.requiresChannel().requestMatchers(r -> !r.getRequestURI().endsWith("/rest/health")).requiresSecure();
		}
		return http.build();
	}

	private static void write(HttpServletResponse res, int status, String message) throws IOException {
		res.setStatus(status);
		res.setContentType("application/json");
		res.getWriter().write("{\"status\":\"" + status + "\",\"message\":\"" + message + "\"}");
	}
}
