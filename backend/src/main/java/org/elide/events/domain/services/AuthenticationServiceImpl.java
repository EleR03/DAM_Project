package org.elide.events.domain.services;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;
import java.util.logging.Logger;

import org.elide.events.domain.identity.AccountStatus;
import org.elide.events.domain.identity.AuthToken;
import org.elide.events.domain.identity.UserAccount;
import org.elide.events.domain.identity.UserRole;
import org.elide.events.security.ApiException;
import org.elide.events.security.JwtService;
import org.elide.events.security.PasswordResetMailer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service("AuthenticationService")
public class AuthenticationServiceImpl implements IAuthenticationService {
	private static final Duration RESET_TTL = Duration.ofHours(1);
	private static final Logger logger = Logger.getLogger(AuthenticationServiceImpl.class.getName());

	@Autowired private IUserAccountRepository users;
	@Autowired private IAuthTokenRepository tokens;
	@Autowired private PasswordEncoder encoder;
	@Autowired private JwtService jwt;
	@Autowired private PasswordResetMailer mailer;

	private final SecureRandom random = new SecureRandom();
	private String dummyHash;

	@Override
	public UserAccount register(String email, String firstName, String lastName, String password, UserRole role) {
		if (role == UserRole.ADMINISTRATOR)
			throw new ApiException(HttpStatus.FORBIDDEN, "Administrator accounts cannot be registered");
		if (role == UserRole.ORGANIZER)
			throw new ApiException(HttpStatus.FORBIDDEN, "Sign up as participant, then request organizer access from your profile");
		validatePassword(password);
		String normalized = IAuthenticationService.normalize(email);
		if (!users.findByEmail(normalized).isEmpty())
			throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
		UserAccount user = new UserAccount(null, normalized, firstName.trim(), lastName.trim(), role);
		user.setStatus(AccountStatus.ACTIVE);
		user.setPasswordHash(encoder.encode(password));
		return users.add(user);
	}

	@Override
	public Session login(String email, String password, UserRole requestedRole) {
		UserAccount user = users.findByEmail(IAuthenticationService.normalize(email)).stream().findFirst().orElse(null);
		String hash = user == null || user.getPasswordHash() == null ? dummyHash() : user.getPasswordHash();
		boolean matches = encoder.matches(password, hash); // always computed: same timing for unknown e-mails
		if (user != null && matches && user.getStatus() == AccountStatus.SUSPENDED)
			throw new ApiException(HttpStatus.FORBIDDEN, "Your account is suspended."
					+ (user.getSuspensionReason() == null ? "" : " Reason: " + user.getSuspensionReason()));
		if (user == null || !matches || !user.mayLogIn()) {
			logger.warning("Failed login" + (user == null ? "" : " for userId=" + user.getUserId()));
			throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
		}
		// told only after the password was verified, so it reveals nothing to a stranger
		if (requestedRole != null && user.getRole() != requestedRole && user.getRole() != UserRole.ADMINISTRATOR)
			throw new ApiException(HttpStatus.FORBIDDEN,
					"This account does not have " + requestedRole.name().toLowerCase(Locale.ROOT) + " access");
		return open(user);
	}

	/** Rotation: every refresh token works once. */
	@Override
	public Session refresh(String refreshToken) {
		UserAccount user = consume(refreshToken, AuthToken.Type.REFRESH, HttpStatus.UNAUTHORIZED);
		if (!user.mayLogIn())
			throw new ApiException(HttpStatus.UNAUTHORIZED, "Session expired");
		return open(user);
	}

	@Override
	public void logout(String refreshToken) {
		if (refreshToken != null)
			tokens.consume(sha256(refreshToken), AuthToken.Type.REFRESH, Instant.now());
	}

	@Override
	public void forgotPassword(String email) {
		users.findByEmail(IAuthenticationService.normalize(email)).stream().findFirst().filter(UserAccount::mayLogIn)
				.ifPresent(user -> mailer.send(user.getEmail(),
						newToken(user.getUserId(), AuthToken.Type.PASSWORD_RESET, RESET_TTL)));
	}

	@Override
	public void resetPassword(String token, String newPassword) {
		validatePassword(newPassword); // before consuming, so a weak password does not burn the link
		UserAccount user = consume(token, AuthToken.Type.PASSWORD_RESET, HttpStatus.BAD_REQUEST);
		user.setPasswordHash(encoder.encode(newPassword));
		users.update(user);
		tokens.revokeAllOfUser(user.getUserId(), Instant.now());
	}

	@Override
	public void validatePassword(String password) {
		if (password == null || password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72
				|| !password.matches("(?s)(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).*"))
			throw new ApiException(HttpStatus.BAD_REQUEST,
					"Password must have 8-72 characters, an uppercase letter, a number and a special character");
	}

	private Session open(UserAccount user) {
		return new Session(jwt.issue(user.getUserId()),
				newToken(user.getUserId(), AuthToken.Type.REFRESH, REFRESH_TTL), user);
	}

	private String newToken(Integer userId, AuthToken.Type type, Duration ttl) {
		byte[] bytes = new byte[32];
		random.nextBytes(bytes);
		String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
		tokens.add(new AuthToken(userId, type, sha256(token), Instant.now().plus(ttl)));
		return token;
	}

	private UserAccount consume(String token, AuthToken.Type type, HttpStatus failure) {
		String hash = token == null ? "" : sha256(token);
		if (token == null || tokens.consume(hash, type, Instant.now()) != 1)
			throw new ApiException(failure, "Token is invalid or expired");
		UserAccount user = users.getByIdOrNull(tokens.findByTokenHash(hash).orElseThrow().getUserId());
		if (user == null)
			throw new ApiException(failure, "Token is invalid or expired");
		return user;
	}

	private String dummyHash() {
		if (dummyHash == null)
			dummyHash = encoder.encode("no-such-user");
		return dummyHash;
	}

	private static String sha256(String value) {
		try {
			return String.format("%064x", new java.math.BigInteger(1,
					MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
