package org.elide.events.domain.services;

import java.time.Instant;
import java.time.LocalDateTime;

import org.elide.events.domain.event.Event;
import org.elide.events.domain.event.EventStatus;
import org.elide.events.domain.event.SeatStatus;
import org.elide.events.domain.identity.AccountStatus;
import org.elide.events.domain.identity.UserAccount;
import org.elide.events.domain.identity.UserRole;
import org.elide.events.domain.participant.EventView;
import org.elide.events.domain.participant.Favorite;
import org.elide.events.infrastructure.ITransactionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service("ProfileService")
public class ProfileServiceImpl implements IProfileService {
	@Autowired private IUserAccountRepository users;
	@Autowired private IEventRepository events;
	@Autowired private IFavoriteRepository favorites;
	@Autowired private IEventViewRepository views;
	@Autowired private IOrganizerApplicationRepository applications;
	@Autowired private IAuthTokenRepository tokens;
	@Autowired private IUserImageRepository pictures;
	@Autowired private ICategorySubscriptionRepository subscriptions;
	@Autowired private INotificationRepository notifications;
	@Autowired private IAuthenticationService authentication;
	@Autowired private PasswordEncoder encoder;
	@Autowired private ITransactionManager transactionManager;

	@Override
	public void updateProfile(Integer userId, String firstName, String lastName, String phone) {
		transactionManager.runInTransaction(() -> {
			UserAccount user = users.getByIdOrNull(userId);
			user.setFirstName(firstName.trim());
			user.setLastName(lastName.trim());
			user.setPhone(phone == null ? null : phone.trim());
		});
	}

	@Override
	public void changePassword(Integer userId, String currentPassword, String newPassword) {
		authentication.validatePassword(newPassword);
		transactionManager.runInTransaction(() -> {
			UserAccount user = requirePassword(userId, currentPassword);
			user.setPasswordHash(encoder.encode(newPassword));
		});
		tokens.revokeAllOfUser(userId, Instant.now());
	}

	@Override
	public void deleteAccount(Integer userId, String password) {
		transactionManager.runInTransaction(() -> {
			UserAccount user = requirePassword(userId, password);
			if (user.getRole() == UserRole.ADMINISTRATOR)
				throw new BusinessRuleViolationException("An administrator account cannot be deleted here");
			boolean sellingNow = events.findStats(false, userId, SeatStatus.SOLD).stream()
					.anyMatch(e -> e.status == EventStatus.PUBLISHED && e.sold > 0 && e.startAt.isAfter(LocalDateTime.now()));
			if (sellingNow)
				throw new BusinessRuleViolationException("Cancel your upcoming events with sold tickets first");
			user.setEmail("deleted-" + userId + "@deleted.invalid");
			user.setFirstName("Deleted");
			user.setLastName("Account");
			user.setPhone(null);
			user.setPasswordHash(null);
			user.setStatus(AccountStatus.DELETED);
			pictures.findByUserId(userId).ifPresent(p -> pictures.delete(p));
			subscriptions.findByUserId(userId).forEach(s -> subscriptions.delete(s));
			notifications.findByUserIdOrderByNotificationIdDesc(userId).forEach(n -> notifications.delete(n));
			favorites.findByUserId(userId).forEach(favorites::delete);
			views.findByUserId(userId).forEach(views::delete);
			applications.findByUserIdOrderByApplicationIdDesc(userId).forEach(applications::delete);
		});
		tokens.revokeAllOfUser(userId, Instant.now());
	}

	@Override
	public void recordView(Integer userId, Integer eventId) {
		visible(eventId);
		transactionManager.runInTransaction(() -> {
			users.getByIdForUpdate(userId); // two tabs cannot insert the same row twice
			EventView view = views.findByUserIdAndEventId(userId, eventId).orElse(null);
			if (view == null) {
				view = new EventView();
				view.setUserId(userId);
				view.setEventId(eventId);
				view.setFirstViewedAt(LocalDateTime.now());
			}
			view.setLastViewedAt(LocalDateTime.now());
			view.setViewCount(view.getViewCount() + 1);
			views.add(view);
		});
	}

	@Override
	public boolean setFavorite(Integer userId, Integer eventId, boolean favorite) {
		visible(eventId);
		transactionManager.runInTransaction(() -> {
			users.getByIdForUpdate(userId);
			Favorite existing = favorites.findByUserIdAndEventId(userId, eventId).orElse(null);
			if (favorite && existing == null) {
				Favorite added = new Favorite();
				added.setUserId(userId);
				added.setEventId(eventId);
				favorites.add(added);
			} else if (!favorite && existing != null)
				favorites.delete(existing);
		});
		return favorite;
	}

	private void visible(Integer eventId) {
		Event event = events.getByIdOrNull(eventId);
		if (event == null || event.getStatus() == EventStatus.DRAFT)
			throw new BusinessRuleViolationException("Event not found: " + eventId);
	}

	private UserAccount requirePassword(Integer userId, String password) {
		UserAccount user = users.getByIdOrNull(userId);
		if (user == null || user.getPasswordHash() == null || !encoder.matches(password, user.getPasswordHash()))
			throw new BusinessRuleViolationException("The current password is not correct");
		return user;
	}
}
