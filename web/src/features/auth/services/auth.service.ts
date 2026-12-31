import type { ServiceResult } from "@/shared/types";
import type {
    AuthPayload,
    ForgotPasswordPayload,
    LoginPayload,
    LogoutResponse,
    ResetPasswordPayload,
    SignupPayload,
} from "../types/auth.types";
import {
    api,
    clearAccessToken,
    setAccessToken,
    setRefreshHandler,
} from "@/shared/services";

/** REST SERVICE CONSUMER LAYER - authentication. */
const AUTH_ROUTES = {
    FORGOT_PASSWORD: "/auth/forgot-password",
    LOGIN: "/auth/login",
    LOGOUT: "/auth/logout",
    ME: "/auth/me",
    REFRESH: "/auth/refresh",
    REGISTER: "/auth/register",
    RESET_PASSWORD: "/auth/reset-password",
};

class AuthService {
    async getStatus(): Promise<ServiceResult<AuthPayload>> {
        try {
            const { data } = await api.get<AuthPayload>(AUTH_ROUTES.ME);
            return { data: this.handleAuthPayload(data), success: true };
        } catch (error: any) {
            return {
                error: this.handleError(error, "get auth status"),
                success: false,
            };
        }
    }

    async refreshAccessToken(): Promise<string | null> {
        try {
            const { data } = await api.post<AuthPayload>(AUTH_ROUTES.REFRESH);
            const payload = this.handleAuthPayload(data);
            return payload.accessToken ?? null;
        } catch {
            clearAccessToken();
            return null;
        }
    }

    async logout(): Promise<ServiceResult<LogoutResponse>> {
        clearAccessToken();

        try {
            const { data } = await api.post<LogoutResponse>(AUTH_ROUTES.LOGOUT);
            return { data, success: true };
        } catch (error: any) {
            return {
                error: this.handleError(error, "logout"),
                success: false,
            };
        }
    }

    async login(payload: LoginPayload): Promise<ServiceResult<AuthPayload>> {
        try {
            const { data } = await api.post<AuthPayload>(AUTH_ROUTES.LOGIN, payload);
            return { data: this.handleAuthPayload(data), success: true };
        } catch (error: any) {
            return { error: this.handleError(error, "login"), success: false };
        }
    }

    async signup(payload: SignupPayload): Promise<ServiceResult<AuthPayload>> {
        try {
            const { data } = await api.post<AuthPayload>(AUTH_ROUTES.REGISTER, payload);
            return { data: this.handleAuthPayload(data), success: true };
        } catch (error: any) {
            return { error: this.handleError(error, "create account"), success: false };
        }
    }

    async forgotPassword(payload: ForgotPasswordPayload): Promise<ServiceResult<AuthPayload>> {
        try {
            const { data } = await api.post<AuthPayload>(AUTH_ROUTES.FORGOT_PASSWORD, payload);
            return { data, success: true };
        } catch (error: any) {
            return { error: this.handleError(error, "send reset code"), success: false };
        }
    }

    async resetPassword(payload: ResetPasswordPayload): Promise<ServiceResult<AuthPayload>> {
        try {
            const { data } = await api.post<AuthPayload>(AUTH_ROUTES.RESET_PASSWORD, payload);
            return { data, success: true };
        } catch (error: any) {
            return { error: this.handleError(error, "reset password"), success: false };
        }
    }

    private handleAuthPayload(payload?: AuthPayload): AuthPayload {
        if (!payload) {
            return {};
        }

        if (payload.accessToken) {
            setAccessToken(payload.accessToken);
        }

        return payload;
    }

    private handleError(error: any, operation: string): string {
        return error?.response?.data?.detail
            || error?.response?.data?.message
            || error?.message
            || `Failed to ${operation}`;
    }
}

export const authService = new AuthService();

setRefreshHandler(() => authService.refreshAccessToken());
