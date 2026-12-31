import path from "path"
import tailwindcss from "@tailwindcss/vite"
import react from "@vitejs/plugin-react"
import { defineConfig } from "vite"

// https://vite.dev/config/
export default defineConfig({
    plugins: [react(), tailwindcss()],
    resolve: {
        alias: {
            "@": path.resolve(__dirname, "./src"),
        },
    },
    server: {
        // same origin in development too, so the SameSite=Strict refresh cookie works
        proxy: {
            "/rest": {
                target: "http://localhost:8088",
                rewrite: (url) => `/elide${url}`,
                cookiePathRewrite: { "/elide/rest/auth": "/rest/auth" },
            },
        },
    },
})
