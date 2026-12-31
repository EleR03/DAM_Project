package org.elide.events.security;

import java.util.logging.Logger;

import org.elide.events.domain.identity.UserAccount;
import org.elide.events.domain.identity.UserRole;
import org.elide.events.domain.services.IAuthenticationService;
import org.elide.events.domain.services.IAuthorizationService;
import org.elide.events.domain.services.IUserAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the first administrator from environment variables; no password is stored in the source code. */
@Component
public class AdminBootstrap implements ApplicationRunner {
	@Autowired private IUserAccountRepository users;
	@Autowired private org.elide.events.domain.services.ISubscriptionService subscriptions;
	@Autowired private org.elide.events.domain.services.IEventRepository events;
	@Autowired private PasswordEncoder encoder;
	@Autowired private IAuthenticationService auth;
	@Autowired private IAuthorizationService authorization;
	@Value("${ADMIN_EMAIL:}") private String email;
	@Value("${ADMIN_PASSWORD:}") private String password;

	@Override
	public void run(ApplicationArguments args) {
		authorization.initRoles();
		subscriptions.initPlans();
		events.fillMissingCategory(org.elide.events.domain.event.EventCategory.OTHER);
		if (email.isBlank() || password.isBlank() || !users.findByEmail(IAuthenticationService.normalize(email)).isEmpty())
			return;
		auth.validatePassword(password);
		UserAccount admin = new UserAccount(null, IAuthenticationService.normalize(email), "System", "Administrator",
				UserRole.ADMINISTRATOR);
		admin.setPasswordHash(encoder.encode(password));
		users.add(admin);
		Logger.getLogger(AdminBootstrap.class.getName()).info("Administrator account created");
	}
}
