package org.elide.events.domain.venue;

import java.util.List;

/** Value object (enum): ready-made hall layouts. The last rows are VIP, the ends of row A are accessible. */
public enum HallModel {
	SMALL(6, 10, 1, List.of(5)),
	STANDARD(10, 14, 2, List.of(4, 10)),
	LARGE(14, 18, 3, List.of(5, 13));

	private final int rows;
	private final int seatsPerRow;
	private final int vipRows;
	private final List<Integer> aisles; // an aisle follows these seat numbers

	HallModel(int rows, int seatsPerRow, int vipRows, List<Integer> aisles) {
		this.rows = rows;
		this.seatsPerRow = seatsPerRow;
		this.vipRows = vipRows;
		this.aisles = aisles;
	}

	public int getRows() { return rows; }
	public int getSeatsPerRow() { return seatsPerRow; }
	public int getVipRows() { return vipRows; }
	public List<Integer> getAisles() { return aisles; }

	public SeatType typeOf(int rowIndex, int seatNumber) {
		if (rowIndex >= rows - vipRows)
			return SeatType.VIP;
		if (rowIndex == 0 && (seatNumber <= 2 || seatNumber > seatsPerRow - 2))
			return SeatType.ACCESSIBLE;
		return SeatType.STANDARD;
	}
}
