import { AxiosError } from "axios";

export const errorMessage = (error: unknown, fallback: string) =>
    (error instanceof AxiosError && (error.response?.data as { message?: string } | undefined)?.message) || fallback;

export const money = (value: number, currency: string) => `${value.toFixed(2)} ${currency}`;
