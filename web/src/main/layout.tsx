import { Logo } from "@/shared/components/common/logo";
import { Link, Outlet } from "react-router-dom";
import { LogOut, Moon, Sun } from "lucide-react";
import { useAuthActions, useAuthStatus } from "@/features/auth/hooks";
import { NotificationsMenu } from "@/features/notifications/notifications-menu";
import { UserAvatar } from "@/shared/components/common/user-avatar";
import { useTheme } from "@/shared/components/theme/theme-provider";
import { Button } from "@/shared/components/ui/button";
import { Sidebar } from "@/shared/components/ui/sidebar";
import { ROUTES } from "@/shared/constants";
import { MainSidebar } from "./main-sidebar";

export const Layout = () => {
    const { user } = useAuthStatus();
    const { logout, isLoggingOut } = useAuthActions();
    const { theme, setTheme } = useTheme();
    const name = `${user?.firstName ?? ""} ${user?.lastName ?? ""}`;

    return (
        <div className="flex h-dvh w-full flex-col">
            <header className="flex h-12 shrink-0 items-center justify-between gap-2 border-b bg-background px-3">
                <Link to={ROUTES.EVENTS} aria-label="Elide Events: events page"><Logo /></Link>
                <div className="flex items-center gap-2 text-sm">
                    <NotificationsMenu />
                    <Button variant="outline" size="icon" aria-label="Change theme" onClick={() => setTheme(theme === "dark" ? "light" : "dark")}>
                        {theme === "dark" ? <Sun /> : <Moon />}
                    </Button>
                    <Link to={ROUTES.PROFILE} className="flex items-center gap-2" aria-label="Open profile">
                        {user && <UserAvatar userId={user.id} name={name} />}
                        <span className="hidden text-muted-foreground sm:inline">{name} · {user?.role.toLowerCase()}</span>
                    </Link>
                    <Button variant="outline" size="sm" disabled={isLoggingOut} onClick={() => logout()}>
                        <LogOut /> <span className="sr-only sm:not-sr-only">Log out</span>
                    </Button>
                </div>
            </header>
            <div className="flex min-h-0 flex-1">
                <Sidebar width="3rem" expandedWidth="12rem">
                    <MainSidebar />
                </Sidebar>
                <Sidebar.Inset rounded="none" className="min-h-0 overflow-y-auto">
                    {user?.status === "PENDING" && (
                        <p className="section-block m-3 p-3 text-sm">Your organizer account is waiting for administrator approval.</p>
                    )}
                    <Outlet />
                </Sidebar.Inset>
            </div>
        </div>
    );
};
