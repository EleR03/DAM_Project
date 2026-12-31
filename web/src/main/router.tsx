import { createBrowserRouter, Navigate } from "react-router-dom";
import { AuthProtected } from "@/features/auth/protected";
import { ROUTES } from "@/shared/constants";
import { Layout } from "./layout";

const auth = () => import("@/features/auth/auth.page");

export const router = createBrowserRouter([
    {
        hydrateFallbackElement: <div className="p-4 text-sm text-muted-foreground">Loading...</div>,
        children: [
            {
                element: <AuthProtected />,
                children: [
                    {
                        element: <Layout />,
                        children: [
                            { path: ROUTES.EVENTS, lazy: () => import("@/features/ticketing/showtimes.page") },
                            { path: ROUTES.SEATS, lazy: () => import("@/features/ticketing/seat-map.page") },
                            { path: ROUTES.CHECKOUT, lazy: () => import("@/features/ticketing/checkout.page") },
                            { path: ROUTES.TICKETS, lazy: () => import("@/features/ticketing/tickets.page") },
                            { path: ROUTES.ORGANIZER, lazy: () => import("@/features/organizer/organizer.page") },
                            { path: ROUTES.ADMIN, lazy: () => import("@/features/admin/admin.page") },
                            { path: ROUTES.SUBSCRIPTION, lazy: () => import("@/features/subscription/subscription.page") },
                            { path: ROUTES.DRAFTS, lazy: () => import("@/features/organizer/drafts.page") },
                            { path: ROUTES.NEW_SHOW, lazy: () => import("@/features/organizer/new-show.page") },
                            { path: ROUTES.HALLS, lazy: () => import("@/features/organizer/halls.page") },
                            { path: ROUTES.MAP, lazy: () => import("@/features/map/map.page") },
                            { path: ROUTES.PROFILE, lazy: () => import("@/features/profile/profile.page") },
                            { path: ROUTES.STATISTICS, lazy: () => import("@/features/organizer/statistics.page") },
                            { path: ROUTES.REPORT, lazy: () => import("@/features/organizer/event-report.page") },
                        ],
                    },
                ],
            },
            { path: ROUTES.AUTH, lazy: auth },
            { path: ROUTES.LOGIN, lazy: auth },
            { path: ROUTES.ORGANIZER_LOGIN, lazy: auth },
            { path: ROUTES.ADMIN_LOGIN, lazy: auth },
            { path: ROUTES.SIGN_UP, lazy: auth },
            { path: ROUTES.FORGOT_PASSWORD, lazy: auth },
            { path: "*", element: <Navigate to={ROUTES.EVENTS} replace /> },
        ],
    },
]);
