package org.elide.events.domain.participant;

import java.time.LocalDateTime;

import javax.persistence.*;

/** History of visited events. */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = { "userId", "eventId" }))
public class EventView {
	@Id @GeneratedValue
	private Integer viewId;
	private Integer userId;
	private Integer eventId;
	private LocalDateTime firstViewedAt;
	private LocalDateTime lastViewedAt;
	private int viewCount;

	public Integer getViewId() { return viewId; }
	public Integer getUserId() { return userId; }
	public void setUserId(Integer userId) { this.userId = userId; }
	public Integer getEventId() { return eventId; }
	public void setEventId(Integer eventId) { this.eventId = eventId; }
	public LocalDateTime getFirstViewedAt() { return firstViewedAt; }
	public void setFirstViewedAt(LocalDateTime firstViewedAt) { this.firstViewedAt = firstViewedAt; }
	public LocalDateTime getLastViewedAt() { return lastViewedAt; }
	public void setLastViewedAt(LocalDateTime lastViewedAt) { this.lastViewedAt = lastViewedAt; }
	public int getViewCount() { return viewCount; }
	public void setViewCount(int viewCount) { this.viewCount = viewCount; }
}
