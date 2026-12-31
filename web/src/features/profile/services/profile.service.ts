/** REST SERVICE CONSUMER LAYER - the signed-in person. */
import { api } from "@/shared/services";
import type { EventCardDto, OrderHistoryDto, OrganizerRequestDto } from "../types/profile.types";

export class ProfileService {
    static async update(values: { firstName: string; lastName: string; phone: string }) {
        await api.put("/me", values);
    }

    static async changePassword(values: { currentPassword: string; newPassword: string }) {
        await api.put("/me/password", values);
    }

    static async deleteAccount(currentPassword: string) {
        await api.post("/me/delete", { currentPassword });
    }

    static async uploadPicture(file: File) {
        const data = new FormData();
        data.append("file", file);
        await api.post("/me/avatar", data, { headers: { "Content-Type": "multipart/form-data" } });
    }

    static async removePicture() {
        await api.delete("/me/avatar");
    }

    static async getHistory() {
        return (await api.get<EventCardDto[]>("/me/history")).data;
    }

    static async getFavorites() {
        return (await api.get<EventCardDto[]>("/me/favorites")).data;
    }

    static async getOrders() {
        return (await api.get<OrderHistoryDto[]>("/me/orders")).data;
    }

    static async getRequests() {
        return (await api.get<OrganizerRequestDto[]>("/me/organizer-request")).data;
    }

    static async apply(data: FormData) {
        await api.post("/me/organizer-request", data, { headers: { "Content-Type": "multipart/form-data" } });
    }
}
