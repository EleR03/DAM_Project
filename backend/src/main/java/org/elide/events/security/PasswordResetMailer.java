package org.elide.events.security;

import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class PasswordResetMailer {
	private static final Logger logger = Logger.getLogger(PasswordResetMailer.class.getName());
	private final ObjectProvider<JavaMailSender> sender; // absent when spring.mail.host is not set
	private final String publicUrl;
	private final String from;

	public PasswordResetMailer(ObjectProvider<JavaMailSender> sender,
			@Value("${app.public-url}") String publicUrl, @Value("${app.mail.from:}") String from) {
		this.sender = sender;
		this.publicUrl = publicUrl.replaceAll("/+$", "");
		this.from = from;
	}

	/** Asynchronous, so the response time does not reveal whether the account exists. The token is never logged. */
	public void send(String email, String token) {
		JavaMailSender mail = sender.getIfAvailable();
		if (mail == null) {
			logger.warning("SMTP is not configured: password reset e-mail not sent");
			return;
		}
		CompletableFuture.runAsync(() -> {
			SimpleMailMessage message = new SimpleMailMessage();
			message.setTo(email);
			if (!from.isBlank())
				message.setFrom(from);
			message.setSubject("Elide Events - password reset");
			message.setText("Reset your password (valid 1 hour):\n" + publicUrl + "/auth/forgot-password?token=" + token);
			mail.send(message);
		}).exceptionally(e -> {
			logger.severe("Password reset e-mail failed: " + e.getMessage());
			return null;
		});
	}
}
