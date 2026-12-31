export type Role = "PARTICIPANT" | "ORGANIZER" | "ADMINISTRATOR";

export interface User {
    id: number;
    email: string;
    firstName: string;
    lastName: string;
    phone: string | null;
    role: Role;
    status: "PENDING" | "ACTIVE" | "SUSPENDED" | "DELETED" | "REJECTED";
    permissions: string[];
}

export interface AuthPayload {
    accessToken?: string;
    user?: User;
    message?: string;
}

export interface LoginPayload {
    email: string;
    password: string;
    role?: Role;
}

export interface SignupPayload {
    email: string;
    firstName: string;
    lastName: string;
    password: string;
    role: "PARTICIPANT";
}

export interface ForgotPasswordPayload {
    email: string;
}

export interface ResetPasswordPayload {
    token: string;
    newPassword: string;
}

export interface LogoutResponse {
    message: string;
}
