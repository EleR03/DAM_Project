package org.elide.events.domain.participant;

import java.time.LocalDateTime;

import javax.persistence.*;

/** In-app notification. */
@Entity
public class Notification {
	@Id @GeneratedValue
	private Integer notificationId;
	private Integer userId;
	private Integer eventId;
	private String link; // page opened by a click; null = the event
	@Column(length = 500)
	private String message;
	private LocalDateTime createdAt;
	private LocalDateTime readAt;

	public Integer getNotificationId() { return notificationId; }
	public Integer getUserId() { return userId; }
	public void setUserId(Integer userId) { this.userId = userId; }
	public Integer getEventId() { return eventId; }
	public void setEventId(Integer eventId) { this.eventId = eventId; }
	public String getLink() { return link; }
	public void setLink(String link) { this.link = link; }
	public String getMessage() { return message; }
	public void setMessage(String message) { this.message = message; }
	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
	public LocalDateTime getReadAt() { return readAt; }
	public void setReadAt(LocalDateTime readAt) { this.readAt = readAt; }
}
