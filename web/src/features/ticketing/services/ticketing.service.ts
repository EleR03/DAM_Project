/** REST SERVICE CONSUMER LAYER - programme, seats, orders and tickets. */
import { api } from "@/shared/services";
import type { LocationDto, OrderDto, PageResult, PinDto, ShowtimeFilters, SeatMapDto, Showtime, TicketDto } from "../types/ticketing.types";

export class TicketingService {
    private static readonly WORKFLOW = "/service/workflow";

    static async getShowtimes(filters: ShowtimeFilters) {
        const params = Object.fromEntries(Object.entries(filters).filter(([, value]) => value !== ""));
        return (await api.get<PageResult<Showtime>>("/data/showtimes", { params })).data;
    }

    static async getLocations() {
        return (await api.get<LocationDto[]>("/data/showtimes/locations")).data;
    }

    static async getPins() {
        return (await api.get<PinDto[]>("/data/showtimes/pins")).data;
    }

    static async recordView(eventId: number) {
        await api.post(`/me/history/${eventId}`);
    }

    static async setFavorite(eventId: number, value: boolean) {
        await api.put(`/me/favorites/${eventId}`, null, { params: { value } });
    }

    static async getSeatMap(eventId: number) {
        return (await api.get<SeatMapDto>(`/data/events/${eventId}/seatmap`)).data;
    }

    /** Holds the seats for 10 minutes, then opens the order; returns the order id. */
    static async reserve(eventId: number, eventSeatIds: number[]) {
        const params = new URLSearchParams({ eventId: String(eventId) });
        eventSeatIds.forEach((id) => params.append("eventSeatIds", String(id)));
        const holdId = (await api.post<number>(`${this.WORKFLOW}/holdSeats`, null, { params })).data;
        return (await api.post<number>(`${this.WORKFLOW}/createOrder`, null, { params: { holdId } })).data;
    }

    static async getOrder(orderId: number) {
        return (await api.get<OrderDto>(`/data/orders/${orderId}`)).data;
    }

    static async simulatePayment(orderId: number) {
        await api.post("/service/checkout/simulatePayment", null, { params: { orderId } });
    }

    static async cancelOrder(orderId: number) {
        await api.post(`${this.WORKFLOW}/failPayment`, null, { params: { orderId } });
    }

    static async getMyTickets(page: number) {
        return (await api.get<PageResult<TicketDto>>("/data/tickets", { params: { page } })).data;
    }
}
