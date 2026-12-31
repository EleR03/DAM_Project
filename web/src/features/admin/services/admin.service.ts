/** REST SERVICE CONSUMER LAYER */
import type { User } from "@/features/auth/types";
import type { OrganizerRequestDto } from "@/features/profile/types/profile.types";
import { api } from "@/shared/services";
import type { AdminHallDto, AdminUserDto, AuditDto, Dashboard, RoleMatrix } from "../types/admin.types";

export class AdminService {
    static async getDashboard() {
        return (await api.get<Dashboard>("/admin/dashboard")).data;
    }

    static async getPendingOrganizers() {
        return (await api.get<User[]>("/admin/organizers/pending")).data;
    }

    static async approveOrganizer(organizerId: number) {
        await api.post("/service/workflow/approveOrganizer", null, { params: { organizerId } });
    }

    static async getApplications() {
        return (await api.get<OrganizerRequestDto[]>("/admin/applications")).data;
    }

    static async approveApplication(id: number) {
        await api.post(`/admin/applications/${id}/approve`);
    }

    static async rejectApplication(id: number, reason: string) {
        await api.post(`/admin/applications/${id}/reject`, null, { params: { reason } });
    }

    static async downloadDocument(id: number, name: string) {
        const { data } = await api.get<Blob>(`/admin/applications/${id}/document`, { responseType: "blob" });
        const link = document.createElement("a");
        link.href = URL.createObjectURL(data);
        link.download = name;
        link.click();
        setTimeout(() => URL.revokeObjectURL(link.href), 1000);
    }

    static async getUsers(text: string, role: string, status: string) {
        return (await api.get<AdminUserDto[]>("/admin/users", { params: { text, role: role || undefined, status: status || undefined } })).data;
    }

    static async setStatus(id: number, value: "ACTIVE" | "SUSPENDED", reason?: string) {
        await api.put(`/admin/users/${id}/status`, null, { params: { value, reason } });
    }

    static async getHalls() {
        return (await api.get<AdminHallDto[]>("/admin/halls")).data;
    }

    static async deleteHall(id: number) {
        await api.delete(`/admin/halls/${id}`);
    }

    static async getEvents() {
        return (await api.get<{ eventId: number; title: string; status: string; startAt: string }[]>("/data/events")).data;
    }

    static async cancelEvent(eventId: number) {
        await api.post("/service/workflow/cancelEvent", null, { params: { eventId } });
    }

    static async getAudit() {
        return (await api.get<AuditDto[]>("/admin/audit")).data;
    }

    static async getRoleMatrix() {
        return (await api.get<RoleMatrix>("/admin/roles")).data;
    }
}
