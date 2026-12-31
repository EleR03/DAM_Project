package org.elide.events.domain.event;


import javax.persistence.*;

/** Presentation picture of an event, stored in the database (hosting disks are not persistent). */
@Entity
public class EventImage {
	@Id @GeneratedValue
	private Integer imageId;
	@Column(unique = true)
	private Integer eventId;
	private String contentType;
	@Column(length = 3000000)
	private byte[] data;

	public Integer getImageId() { return imageId; }
	public Integer getEventId() { return eventId; }
	public void setEventId(Integer eventId) { this.eventId = eventId; }
	public String getContentType() { return contentType; }
	public void setContentType(String contentType) { this.contentType = contentType; }
	public byte[] getData() { return data; }
	public void setData(byte[] data) { this.data = data; }
}
