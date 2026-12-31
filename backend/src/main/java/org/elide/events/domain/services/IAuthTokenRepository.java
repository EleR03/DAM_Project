package org.elide.events.domain.services;

import java.time.Instant;
import java.util.Optional;

import org.elide.events.domain.identity.AuthToken;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

/** All queries are parameterized (CNF05). */
public interface IAuthTokenRepository extends IEntityRepository<AuthToken> {

	Optional<AuthToken> findByTokenHash(String tokenHash);

	/** Atomic single use: returns 1 only for the one caller that consumes a still valid token. */
	@Transactional
	@Modifying
	@Query("update AuthToken t set t.revokedAt = :now where t.tokenHash = :hash and t.type = :type "
			+ "and t.revokedAt is null and t.expiresAt > :now")
	int consume(@Param("hash") String tokenHash, @Param("type") AuthToken.Type type, @Param("now") Instant now);

	/** Ends every session and pending reset of a user. */
	@Transactional
	@Modifying
	@Query("update AuthToken t set t.revokedAt = :now where t.userId = :userId and t.revokedAt is null")
	int revokeAllOfUser(@Param("userId") Integer userId, @Param("now") Instant now);
}
