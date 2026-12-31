export const env = {
    API_URL: (import.meta.env.VITE_API_URL as string | undefined) || "/rest",
    API_TIMEOUT: 30_000,
} as const;
