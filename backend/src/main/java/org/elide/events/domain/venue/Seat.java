package org.elide.events.domain.venue;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;

/** Component entity of the Hall aggregate: a physical seat (identity is local to the hall). */
@Entity
@JsonIgnoreProperties(ignoreUnknown = true)
public class Seat implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id @GeneratedValue
	private Integer seatId;
	private String rowLabel;   // A, B, C ...
	private int seatNumber;    // 1, 2, 3 ...
	private boolean accessible = false;
	@javax.persistence.Enumerated(javax.persistence.EnumType.STRING)
	private SeatType seatType = SeatType.STANDARD;
	private boolean active = true;

	// back-reference to the aggregate root (owning side of the Hall.seats relationship)
	@ManyToOne
	@JsonBackReference("hallSeats")
	private Hall hall;

	public Seat() {
		super();
	}

	public Seat(Integer seatId, String rowLabel, int seatNumber) {
		super();
		this.seatId = seatId;
		this.rowLabel = rowLabel;
		this.seatNumber = seatNumber;
	}

	/** Computed value, e.g. "A12". */
	public String getLabel() {
		return rowLabel + seatNumber;
	}

	public Hall getHall() { return hall; }
	public void setHall(Hall hall) { this.hall = hall; }
	public Integer getSeatId() { return seatId; }
	public void setSeatId(Integer seatId) { this.seatId = seatId; }
	public String getRowLabel() { return rowLabel; }
	public void setRowLabel(String rowLabel) { this.rowLabel = rowLabel; }
	public int getSeatNumber() { return seatNumber; }
	public void setSeatNumber(int seatNumber) { this.seatNumber = seatNumber; }
	public SeatType getSeatType() { return seatType == null ? SeatType.STANDARD : seatType; }
	public void setSeatType(SeatType seatType) {
		this.seatType = seatType;
		this.accessible = SeatType.ACCESSIBLE.equals(seatType);
	}
	public boolean isAccessible() { return accessible; }
	public void setAccessible(boolean accessible) { this.accessible = accessible; }
	public boolean isActive() { return active; }
	public void setActive(boolean active) { this.active = active; }

	@Override
	public String toString() {
		return "Seat [" + getLabel() + "]";
	}
}
