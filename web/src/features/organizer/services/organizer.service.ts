/** REST SERVICE CONSUMER LAYER - halls and shows of an organizer. */
import { api } from "@/shared/services";
import type { SaleDto, AttendeeDto, EventStatDto, HallDto, HallModelDto, MyShowDto, NewShow, SalesReportDto } from "../types/organizer.types";

/** yyyy-MM-ddTHH:mm:ss in the wall-clock time typed by the organizer (no UTC conversion). */
const localDateTime = (date: Date) =>
    new Date(date.getTime() - date.getTimezoneOffset() * 60_000).toISOString().slice(0, 19);

export class OrganizerService {
    static async getHalls() {
        return (await api.get<HallDto[]>("/data/halls")).data;
    }

    static async getModels() {
        return (await api.get<HallModelDto[]>("/data/halls/models")).data;
    }

    static async createHall(hall: { venueName: string; city: string; hallName: string; model: string; address: string; latitude: number | null; longitude: number | null }) {
        await api.post("/data/halls", hall);
    }

    static async getMyShows(organizerId: number) {
        return (await api.get<MyShowDto[]>("/data/events", { params: { organizerId } })).data;
    }

    static async createShow(show: NewShow) {
        const start = new Date(show.startAt);
        const end = new Date(start.getTime() + Number(show.minutes) * 60_000);
        const { data: eventId } = await api.post<number>("/service/workflow/createDraftEvent", null, {
            params: { hallId: show.hallId, title: show.title, startAt: localDateTime(start), endAt: localDateTime(end), basePrice: show.basePrice },
        });
        await this.saveContent(eventId, show.category, show.about, show.image);
    }

    static async saveContent(eventId: number, category: string, about: string, image: File | null) {
        await api.put(`/data/events/${eventId}/details`, { category, about });
        if (!image) return;
        const data = new FormData();
        data.append("file", image);
        await api.post(`/data/events/${eventId}/image`, data, { headers: { "Content-Type": "multipart/form-data" } });
    }

    static async cancel(eventId: number) {
        await api.post("/service/workflow/cancelEvent", null, { params: { eventId } });
    }

    static async removeDraft(eventId: number) {
        await api.delete(`/data/events/${eventId}`);
    }

    static async getStatistics() {
        return (await api.get<EventStatDto[]>("/organizer/statistics")).data;
    }

    static async getSales() {
        return (await api.get<SaleDto[]>("/organizer/sales")).data;
    }

    static async getReport(eventId: number) {
        return (await api.get<SalesReportDto>(`/service/workflow/getEventSalesReport/${eventId}`)).data;
    }

    static async getAttendees(eventId: number) {
        return (await api.get<AttendeeDto[]>(`/organizer/events/${eventId}/attendees`)).data;
    }

    static async validateTicket(eventId: number, qrToken: string) {
        return (await api.post<{ result: string; seatLabel: string | null }>("/service/workflow/validateTicket", null, { params: { eventId, qrToken } })).data;
    }

    static async publish(eventId: number) {
        await api.post("/service/workflow/publishEvent", null, { params: { eventId } });
    }
}
