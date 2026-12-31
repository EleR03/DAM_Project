package org.elide.events.domain.services;

import java.time.LocalDateTime;
import java.util.List;

import org.elide.events.domain.event.SeatStatus;
import org.elide.events.domain.identity.UserRole;
import org.elide.events.domain.sales.Order;
import org.elide.events.domain.event.Event;
import org.elide.events.domain.event.EventCategory;
import org.elide.events.domain.identity.UserAccount;
import org.elide.events.domain.participant.CategorySubscription;
import org.elide.events.domain.participant.Notification;
import org.elide.events.infrastructure.ITransactionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("NotificationService")
public class NotificationServiceImpl implements INotificationService {
	@Autowired private ICategorySubscriptionRepository subscriptions;
	@Autowired private INotificationRepository notifications;
	@Autowired private IEventRepository events;
	@Autowired private IOrderRepository orders;
	@Autowired private IUserAccountRepository users;
	@Autowired private ITransactionManager transactionManager;

	@Override
	public void subscribe(Integer userId, List<EventCategory> categories) {
		transactionManager.runInTransaction(() -> {
			users.getByIdForUpdate(userId);
			List<CategorySubscription> current = subscriptions.findByUserId(userId);
			for (CategorySubscription old : current)
				if (!categories.contains(old.getCategory()))
					subscriptions.delete(old);
			for (EventCategory category : categories.stream().distinct().toArray(EventCategory[]::new))
				if (current.stream().noneMatch(s -> s.getCategory() == category)) {
					CategorySubscription added = new CategorySubscription();
					added.setUserId(userId);
					added.setCategory(category);
					subscriptions.add(added);
				}
		});
	}

	@Override
	public void eventPublished(Integer eventId) {
		transactionManager.runInTransaction(() -> {
			Event event = events.getByIdOrNull(eventId);
			for (CategorySubscription follower : subscriptions.findByCategory(event.getCategory())) {
				UserAccount user = users.getByIdOrNull(follower.getUserId());
				if (user == null || !user.mayLogIn() || user.getRole() != UserRole.PARTICIPANT)
					continue;
				Notification notification = new Notification();
				notification.setUserId(follower.getUserId());
				notification.setEventId(eventId);
				notification.setMessage("New " + event.getCategory().name().toLowerCase() + " event: " + event.getTitle());
				notification.setCreatedAt(LocalDateTime.now());
				notifications.add(notification);
			}
		});
	}

	@Override
	public void markAllRead(Integer userId) {
		transactionManager.runInTransaction(() -> notifications.findByUserIdOrderByNotificationIdDesc(userId).stream()
				.filter(n -> n.getReadAt() == null).forEach(n -> n.setReadAt(LocalDateTime.now())));
	}

	@Override
	public void send(Integer userId, String message, String link, Integer eventId) {
		Notification notification = new Notification();
		notification.setUserId(userId);
		notification.setEventId(eventId);
		notification.setLink(link);
		notification.setMessage(message.length() > 250 ? message.substring(0, 250) : message);
		notification.setCreatedAt(LocalDateTime.now());
		notifications.add(notification);
	}

	@Override
	public void notifyAdministrators(String message, String link) {
		transactionManager.runInTransaction(() -> users.findByRole(UserRole.ADMINISTRATOR)
				.forEach(admin -> send(admin.getUserId(), message, link, null)));
	}

	@Override
	public void ticketsSold(Integer orderId) {
		transactionManager.runInTransaction(() -> {
			Order order = orders.getByIdOrNull(orderId);
			Event event = order == null ? null : events.getByIdOrNull(order.getEventId());
			if (event == null)
				return;
			long sold = event.getEventSeats().stream().filter(s -> s.getStatus() == SeatStatus.SOLD).count();
			send(event.getOrganizerId(), order.getItems().size() + " ticket(s) sold for " + event.getTitle() + " ("
					+ order.getTotal() + " " + order.getCurrency() + "). Sold: " + sold + " / " + event.getEventSeats().size(),
					"/organizer/events/" + event.getEventId(), event.getEventId());
		});
	}
}
