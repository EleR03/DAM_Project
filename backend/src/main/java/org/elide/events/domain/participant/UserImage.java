package org.elide.events.domain.participant;

import javax.persistence.*;

/** Profile picture. */
@Entity
public class UserImage {
	@Id @GeneratedValue
	private Integer imageId;
	@Column(unique = true)
	private Integer userId;
	private String contentType;
	@Column(length = 3000000)
	private byte[] data;

	public Integer getImageId() { return imageId; }
	public Integer getUserId() { return userId; }
	public void setUserId(Integer userId) { this.userId = userId; }
	public String getContentType() { return contentType; }
	public void setContentType(String contentType) { this.contentType = contentType; }
	public byte[] getData() { return data; }
	public void setData(byte[] data) { this.data = data; }
}
