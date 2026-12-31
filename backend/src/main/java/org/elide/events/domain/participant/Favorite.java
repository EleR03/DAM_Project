package org.elide.events.domain.participant;


import javax.persistence.*;

/** A saved event. */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = { "userId", "eventId" }))
public class Favorite {
	@Id @GeneratedValue
	private Integer favoriteId;
	private Integer userId;
	private Integer eventId;

	public Integer getFavoriteId() { return favoriteId; }
	public Integer getUserId() { return userId; }
	public void setUserId(Integer userId) { this.userId = userId; }
	public Integer getEventId() { return eventId; }
	public void setEventId(Integer eventId) { this.eventId = eventId; }
}
