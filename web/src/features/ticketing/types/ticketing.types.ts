import type { Category } from "@/shared/constants/categories";

/** DTO MODEL LAYER - mirrors the read models of the backend. */
export interface Showtime {
    eventId: number;
    title: string;
    startAt: string;
    hallId: number;
    hallName: string;
    venueName: string;
    city: string;
    basePrice: number;
    currency: string;
    availableSeats: number;
    category: Category | null;
}

export interface ShowtimeFilters {
    text: string;
    city: string;
    category: string;
    date: string;
    minPrice: string;
    maxPrice: string;
    venue: string;
    page: number;
}

export interface LocationDto {
    city: string;
    venueName: string;
}

export interface PinDto {
    eventId: number;
    title: string;
    startAt: string;
    venueName: string;
    city: string;
    category: Category | null;
    latitude: number;
    longitude: number;
}

export interface PageResult<T> {
    items: T[];
    page: number;
    totalPages: number;
}

export interface SeatDto {
    eventSeatId: number;
    row: string;
    number: number;
    label: string;
    type: "STANDARD" | "VIP" | "ACCESSIBLE";
    status: "AVAILABLE" | "HELD" | "SOLD" | "BLOCKED";
    price: number;
}

export interface SeatMapDto {
    eventId: number;
    title: string;
    startAt: string;
    status: string;
    currency: string;
    hallName: string;
    venueName: string;
    city: string;
    aisles: number[];
    category: Category;
    about: string | null;
    favorite: boolean;
    seats: SeatDto[];
}

export interface OrderDto {
    orderId: number;
    status: string;
    total: number;
    currency: string;
    remainingSeconds: number;
    simulator: boolean;
    items: { seatLabel: string; ticketTypeName: string; price: number }[];
}

export interface TicketDto {
    ticketId: number;
    qrToken: string;
    eventId: number;
    eventTitle: string;
}
