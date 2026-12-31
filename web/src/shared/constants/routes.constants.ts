const ROUTES = {
    EVENTS: "/events",
    SEATS: "/events/:eventId",
    CHECKOUT: "/checkout/:orderId",
    TICKETS: "/tickets",
    ORGANIZER: "/organizer",
    ADMIN: "/admin",
    SUBSCRIPTION: "/organizer/subscription",
    ADMIN_LOGIN: "/auth/admin",
    MAP: "/map",
    DRAFTS: "/organizer/drafts",
    NEW_SHOW: "/organizer/new",
    HALLS: "/organizer/halls",
    PROFILE: "/profile",
    STATISTICS: "/organizer/statistics",
    REPORT: "/organizer/events/:eventId",
    AUTH: "/auth",
    LOGIN: "/auth/participant",
    ORGANIZER_LOGIN: "/auth/organizer",
    SIGN_UP: "/auth/participant/sign-up",
    FORGOT_PASSWORD: "/auth/forgot-password",
};

export { ROUTES };
