/** DTO MODEL LAYER */
export type RoleMatrix = Record<string, string[]>;

export type Dashboard = Record<string, number>;

export interface AdminUserDto {
    id: number;
    email: string;
    firstName: string;
    lastName: string;
    role: string;
    status: string;
    suspensionReason: string | null;
}

export interface AdminHallDto {
    hallId: number;
    name: string;
    venueName: string;
    city: string;
    capacity: number;
}

export interface AuditDto {
    auditId: number;
    actorId: number;
    action: string;
    details: string;
    createdAt: string;
}
