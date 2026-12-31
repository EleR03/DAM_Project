package org.elide.events.domain.services;

import java.time.Duration;
import java.util.Locale;

import org.elide.events.domain.identity.UserAccount;
import org.elide.events.domain.identity.UserRole;

public interface IAuthenticationService {
	Duration REFRESH_TTL = Duration.ofDays(7);

	/** Result of a successful login or refresh. */
	class Session {
		public final String accessToken;
		public final String refreshToken;
		public final UserAccount user;

		public Session(String accessToken, String refreshToken, UserAccount user) {
			this.accessToken = accessToken;
			this.refreshToken = refreshToken;
			this.user = user;
		}
	}

	static String normalize(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}

	UserAccount register(String email, String firstName, String lastName, String password, UserRole role);

	Session login(String email, String password, UserRole requestedRole);

	Session refresh(String refreshToken);

	void logout(String refreshToken);

	void forgotPassword(String email);

	void resetPassword(String token, String newPassword);

	void validatePassword(String password);
}
