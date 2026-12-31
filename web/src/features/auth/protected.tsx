import { Outlet, Navigate, useLocation } from "react-router-dom";
import Loading from "@/shared/components/common/loading";
import { ROUTES } from "@/shared/constants";
import { useAuthStatus } from "./hooks";

const AuthProtected = () => {
    const location = useLocation();
    const { isAuthenticated, isReady, user } = useAuthStatus();
    if (!isReady) return <Loading overlay="fullscreen" size="sm" message="Checking authentication..." />;
    if (!isAuthenticated) return <Navigate to={ROUTES.AUTH} replace />;
    const redirectPath = getRestrictedRedirect(location.pathname, user?.permissions);
    if (redirectPath) return <Navigate to={redirectPath} replace />;
    return <Outlet />;
};

const RESTRICTED: Record<string, string> = {
    [ROUTES.ADMIN]: "ORGANIZER_APPROVE",
    [ROUTES.ORGANIZER]: "EVENT_CREATE",
    [ROUTES.STATISTICS]: "EVENT_CREATE",
    [ROUTES.SUBSCRIPTION]: "SUBSCRIPTION_VIEW",
    [ROUTES.DRAFTS]: "EVENT_CREATE",
    [ROUTES.NEW_SHOW]: "EVENT_CREATE",
    [ROUTES.HALLS]: "EVENT_CREATE",
    [ROUTES.TICKETS]: "TICKET_VIEW_OWN",
};

/** The server enforces every permission; this only keeps people away from screens they cannot use. */
const getRestrictedRedirect = (pathname: string, permissions: string[] = []) =>
    RESTRICTED[pathname] && !permissions.includes(RESTRICTED[pathname]) ? ROUTES.EVENTS : null;

export { AuthProtected };
