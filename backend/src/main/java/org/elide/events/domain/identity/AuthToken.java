package org.elide.events.domain.identity;

import java.time.Instant;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

/** Refresh / password-reset token. Only the SHA-256 of the token is stored, so a database leak does not expose sessions. */
@Entity
public class AuthToken {
	public enum Type { REFRESH, PASSWORD_RESET }

	@Id @GeneratedValue
	private Integer tokenId;
	private Integer userId;
	@Enumerated(EnumType.STRING)
	private Type type;
	@Column(unique = true, nullable = false, length = 64)
	private String tokenHash;
	private Instant expiresAt;
	private Instant revokedAt;

	protected AuthToken() {
	}

	public AuthToken(Integer userId, Type type, String tokenHash, Instant expiresAt) {
		this.userId = userId;
		this.type = type;
		this.tokenHash = tokenHash;
		this.expiresAt = expiresAt;
	}

	public Integer getUserId() { return userId; }
}
