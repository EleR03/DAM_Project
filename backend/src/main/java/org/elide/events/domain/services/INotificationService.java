package org.elide.events.domain.services;

import java.util.List;

import org.elide.events.domain.event.EventCategory;

public interface INotificationService {
	/** Replaces the categories the user follows. */
	void subscribe(Integer userId, List<EventCategory> categories);

	/** Notifies everyone who follows the category of a freshly published event. */
	void eventPublished(Integer eventId);

	void markAllRead(Integer userId);

	/** One message for one user; link = page of the application, eventId may be null. */
	void send(Integer userId, String message, String link, Integer eventId);

	void notifyAdministrators(String message, String link);

	/** Tells the organizer about a paid order: tickets, amount and how full the event is. */
	void ticketsSold(Integer orderId);
}
