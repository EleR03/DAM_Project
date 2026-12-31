package org.elide.events.domain.organizer;

import java.time.LocalDateTime;

import javax.persistence.*;

/** Request to become a verified organizer: company data and one document. */
@Entity
public class OrganizerApplication {
	@Id @GeneratedValue
	private Integer applicationId;
	private Integer userId;
	private String legalName;
	private String registrationNumber;
	private String taxNumber;
	private String city;
	private String address;
	private String phone;
	private String website;
	private String documentName;
	private String documentType;
	@Column(length = 6000000)
	private byte[] documentData;
	@Enumerated(EnumType.STRING)
	private ApplicationStatus status;
	private LocalDateTime submittedAt;
	private LocalDateTime reviewedAt;
	private Integer reviewedBy;
	private String rejectionReason;

	public Integer getApplicationId() { return applicationId; }
	public Integer getUserId() { return userId; }
	public void setUserId(Integer userId) { this.userId = userId; }
	public String getLegalName() { return legalName; }
	public void setLegalName(String legalName) { this.legalName = legalName; }
	public String getRegistrationNumber() { return registrationNumber; }
	public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
	public String getTaxNumber() { return taxNumber; }
	public void setTaxNumber(String taxNumber) { this.taxNumber = taxNumber; }
	public String getCity() { return city; }
	public void setCity(String city) { this.city = city; }
	public String getAddress() { return address; }
	public void setAddress(String address) { this.address = address; }
	public String getPhone() { return phone; }
	public void setPhone(String phone) { this.phone = phone; }
	public String getWebsite() { return website; }
	public void setWebsite(String website) { this.website = website; }
	public String getDocumentName() { return documentName; }
	public void setDocumentName(String documentName) { this.documentName = documentName; }
	public String getDocumentType() { return documentType; }
	public void setDocumentType(String documentType) { this.documentType = documentType; }
	public byte[] getDocumentData() { return documentData; }
	public void setDocumentData(byte[] documentData) { this.documentData = documentData; }
	public ApplicationStatus getStatus() { return status; }
	public void setStatus(ApplicationStatus status) { this.status = status; }
	public LocalDateTime getSubmittedAt() { return submittedAt; }
	public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
	public LocalDateTime getReviewedAt() { return reviewedAt; }
	public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
	public Integer getReviewedBy() { return reviewedBy; }
	public void setReviewedBy(Integer reviewedBy) { this.reviewedBy = reviewedBy; }
	public String getRejectionReason() { return rejectionReason; }
	public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
}
