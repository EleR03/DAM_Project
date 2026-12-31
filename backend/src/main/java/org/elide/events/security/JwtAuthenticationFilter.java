package org.elide.events.security;

import java.io.IOException;
import java.util.stream.Collectors;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.elide.events.domain.identity.UserAccount;
import org.elide.events.domain.services.IAuthorizationService;
import org.elide.events.domain.services.IUserAccountRepository;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/** Bearer token -> principal. The account is reloaded on every request, so a suspension takes effect immediately. */
class JwtAuthenticationFilter extends OncePerRequestFilter {
	private final JwtService jwt;
	private final IUserAccountRepository users;

	private final IAuthorizationService authorization;

	JwtAuthenticationFilter(JwtService jwt, IUserAccountRepository users, IAuthorizationService authorization) {
		this.authorization = authorization;
		this.jwt = jwt;
		this.users = users;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String header = request.getHeader("Authorization");
		if (header != null && header.startsWith("Bearer ")) {
			UserAccount user = users.getByIdOrNull(jwt.parse(header.substring(7)));
			if (user != null && user.mayLogIn()) {
				SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
						new AuthUser(user.getUserId(), user.getRole()), null,
						authorization.permissionsOf(user.getRole()).stream().map(SimpleGrantedAuthority::new)
								.collect(Collectors.toList())));
			}
		}
		chain.doFilter(request, response);
	}
}
