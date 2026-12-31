/** REST SERVICE CONSUMER LAYER */
import { api } from "@/shared/services";
import type { SubscriptionDto, SubscriptionRowDto } from "../types/subscription.types";

export class SubscriptionService {
    static async getMine() {
        return (await api.get<SubscriptionDto>("/organizer/subscription")).data;
    }

    static async pay() {
        await api.post("/organizer/subscription/pay");
    }

    static async setCancel(value: boolean) {
        await api.post("/organizer/subscription/cancel", null, { params: { value } });
    }

    static async getAll() {
        return (await api.get<SubscriptionRowDto[]>("/admin/subscriptions")).data;
    }

    static async setPrice(value: string) {
        await api.put("/admin/subscriptions/price", null, { params: { value } });
    }

    static async simulateOverdue(organizerId: number, days: number) {
        await api.post(`/admin/subscriptions/${organizerId}/overdue`, null, { params: { days } });
    }
}
