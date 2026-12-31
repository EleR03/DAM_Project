import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { RouterProvider } from "react-router-dom";
import { QueryClientProvider } from "@tanstack/react-query";
import { Toaster } from "sonner";

import { router } from "./router";
import { client } from "@/shared/services";
import { ThemeProvider } from "@/shared/components/theme/theme-provider";
import "@/shared/styles/index.css";

createRoot(document.getElementById("root")!).render(
    <StrictMode>
        <QueryClientProvider client={client}>
            <ThemeProvider>
                <RouterProvider router={router} />
                <Toaster position="bottom-right" expand closeButton />
            </ThemeProvider>
        </QueryClientProvider>
    </StrictMode>,
);
