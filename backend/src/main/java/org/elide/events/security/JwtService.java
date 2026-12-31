package org.elide.events.security;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

/** Short-lived signed access token (HS256, 15 minutes). */
@Service
public class JwtService {
	private static final Duration TTL = Duration.ofMinutes(15);
	private final Key key;

	public JwtService(@Value("${security.jwt.secret}") String secret) {
		// throws WeakKeyException at startup if the secret is shorter than 32 bytes
		this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
	}

	public String issue(Integer userId) {
		Instant now = Instant.now();
		return Jwts.builder().setSubject(String.valueOf(userId)).setIssuedAt(Date.from(now))
				.setExpiration(Date.from(now.plus(TTL))).signWith(key, SignatureAlgorithm.HS256).compact();
	}

	/** User id of a valid token, otherwise null. */
	public Integer parse(String token) {
		try {
			return Integer.valueOf(Jwts.parserBuilder().setSigningKey(key).build()
					.parseClaimsJws(token).getBody().getSubject());
		} catch (JwtException | IllegalArgumentException e) {
			return null;
		}
	}
}
