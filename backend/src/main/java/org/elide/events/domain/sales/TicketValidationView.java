package org.elide.events.domain.sales;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Domain Entity View: result of a QR scan. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TicketValidationView {
	private final TicketScanResult result;
	private final Integer ticketId;
	private final String seatLabel;
	private final String ticketTypeName;

	@JsonCreator
	public TicketValidationView(@JsonProperty("result") TicketScanResult result, @JsonProperty("ticketId") Integer ticketId,
			@JsonProperty("seatLabel") String seatLabel, @JsonProperty("ticketTypeName") String ticketTypeName) {
		super();
		this.result = result;
		this.ticketId = ticketId;
		this.seatLabel = seatLabel;
		this.ticketTypeName = ticketTypeName;
	}

	public boolean isValid() { return TicketScanResult.VALID.equals(result); }
	public TicketScanResult getResult() { return result; }
	public Integer getTicketId() { return ticketId; }
	public String getSeatLabel() { return seatLabel; }
	public String getTicketTypeName() { return ticketTypeName; }

	@Override
	public String toString() {
		return "TicketValidationView [result=" + result + ", ticketId=" + ticketId + ", seat=" + seatLabel
				+ ", type=" + ticketTypeName + "]";
	}
}
