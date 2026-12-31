/** DTO MODEL LAYER */
export interface HallModelDto {
    name: string;
    rows: number;
    seatsPerRow: number;
    vipRows: number;
    aisles: number[];
}

export interface HallDto {
    hallId: number;
    name: string;
    venueName: string;
    city: string;
    capacity: number;
}

export interface MyShowDto {
    eventId: number;
    title: string;
    startAt: string;
    status: string;
    category: string;
    about: string | null;
}

export interface NewShow {
    hallId: string;
    title: string;
    startAt: string;
    minutes: string;
    basePrice: string;
    category: string;
    about: string;
    image: File | null;
}

export interface EventStatDto {
    eventId: number;
    title: string;
    category: string | null;
    status: string;
    startAt: string;
    capacity: number;
    sold: number;
    revenue: number | null;
}

export interface SalesReportDto {
    title: string;
    capacity: number;
    availableSeats: number;
    heldSeats: number;
    soldSeats: number;
    scannedTickets: number;
    grossRevenue: number;
    occupancyRate: number;
}

export interface AttendeeDto {
    seatLabel: string;
    ticketTypeName: string;
    status: string;
    firstName: string;
    lastName: string;
    email: string;
}

export interface SaleDto {
    orderId: number;
    title: string;
    firstName: string;
    lastName: string;
    tickets: number;
    total: number;
    currency: string;
    createdAt: string;
}
