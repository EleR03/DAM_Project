/** REST SERVICE CONSUMER LAYER */
import { api } from "@/shared/services";
import type { NotificationDto } from "../types/notification.types";

export class NotificationService {
    static async getAll() {
        return (await api.get<NotificationDto[]>("/me/notifications")).data;
    }

    static async readAll() {
        await api.post("/me/notifications/read");
    }

    static async getSubscriptions() {
        return (await api.get<string[]>("/me/subscriptions")).data;
    }

    static async subscribe(categories: string[]) {
        await api.put("/me/subscriptions", categories);
    }
}
