import axios, { AxiosError, type InternalAxiosRequestConfig } from "axios";
import type { HttpError } from "../types";
import { env } from "@/shared/constants/env.constants";
import { toast } from "sonner";

declare module "axios" {
    interface InternalAxiosRequestConfig {
        _retry?: boolean;
    }
}

let accessToken: string | null = null;
let refreshHandler: null | (() => Promise<string | null>) = null;
let refreshPromise: Promise<string | null> | null = null;

const api = axios.create({
    baseURL: env.API_URL,
    timeout: env.API_TIMEOUT || 1000000,
    withCredentials: true,
    headers: {
        "Content-Type": "application/json",
        Accept: "application/json , text/event-stream",
    },
});

api.interceptors.request.use((config: InternalAxiosRequestConfig) => {
    if (accessToken) {
        config.headers.set("Authorization", `Bearer ${accessToken}`);
    }
    return config;
});

api.interceptors.response.use(
    (response) => response,
    async (error: AxiosError<HttpError>) => {
        if (error.code === "ECONNABORTED" || !error.response) {
            toast.error("Network connection failed");
            return Promise.reject(new Error("Network connection failed"));
        }

        const originalRequest = error.config;
        const isUnauthorized = error.response?.status === 401;
        const isAuthEndpoint = Boolean(originalRequest?.url?.includes("/auth/login")
            || originalRequest?.url?.includes("/auth/register")
            || originalRequest?.url?.includes("/auth/verify-2fa")
            || originalRequest?.url?.includes("/auth/refresh")
            || originalRequest?.url?.includes("/auth/forgot-password")
            || originalRequest?.url?.includes("/auth/reset-password"));

        if (isUnauthorized && originalRequest && !originalRequest._retry && !isAuthEndpoint && refreshHandler) {
            originalRequest._retry = true;

            if (!refreshPromise) {
                refreshPromise = refreshHandler().finally(() => {
                    refreshPromise = null;
                });
            }

            const newToken = await refreshPromise;
            if (newToken) {
                originalRequest.headers.set("Authorization", `Bearer ${newToken}`);
                return api(originalRequest);
            }
        }

        return Promise.reject(error);
    },
);

const setAccessToken = (token: string | null) => {
    accessToken = token;
};

const getAccessToken = () => accessToken;

const clearAccessToken = () => {
    accessToken = null;
};

const setRefreshHandler = (handler: (() => Promise<string | null>) | null) => {
    refreshHandler = handler;
};

export {
    api,
    clearAccessToken,
    getAccessToken,
    setAccessToken,
    setRefreshHandler,
};
