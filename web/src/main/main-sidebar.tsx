/** Side menu in the Archivium style: icons only, the labels open on hover; a drawer on phones. */
import type { ReactNode } from "react";
import { Archive, BarChart3, CalendarDays, CalendarPlus, Landmark, Map, Megaphone, Shield, Ticket, UserRound, CreditCard } from "lucide-react";
import { useLocation, useNavigate } from "react-router-dom";
import { useAuthStatus } from "@/features/auth/hooks";
import { Button } from "@/shared/components/ui/button";
import { Sidebar, useSidebar } from "@/shared/components/ui/sidebar";
import { ROUTES } from "@/shared/constants";
import { useIsMobile } from "@/shared/hooks";
import { cn } from "@/shared/utils/cn";

interface Item {
    name: string;
    path: string;
    icon: ReactNode;
    permission?: string;
    children?: Item[];
}

const ITEMS: Item[] = [
    { name: "Events", path: ROUTES.EVENTS, icon: <CalendarDays /> },
    { name: "Map", path: ROUTES.MAP, icon: <Map /> },
    { name: "My tickets", path: ROUTES.TICKETS, icon: <Ticket />, permission: "TICKET_VIEW_OWN" },
    {
        name: "My shows", path: ROUTES.ORGANIZER, icon: <Megaphone />, permission: "EVENT_CREATE",
        children: [
            { name: "Published", path: ROUTES.ORGANIZER, icon: <Megaphone /> },
            { name: "Drafts", path: ROUTES.DRAFTS, icon: <Archive /> },
            { name: "Add show", path: ROUTES.NEW_SHOW, icon: <CalendarPlus /> },
            { name: "Halls", path: ROUTES.HALLS, icon: <Landmark /> },
        ],
    },
    { name: "Statistics", path: ROUTES.STATISTICS, icon: <BarChart3 />, permission: "EVENT_CREATE" },
    { name: "Administration", path: ROUTES.ADMIN, icon: <Shield />, permission: "ORGANIZER_APPROVE" },
    { name: "Subscription", path: ROUTES.SUBSCRIPTION, icon: <CreditCard />, permission: "SUBSCRIPTION_VIEW" },
    { name: "Profile", path: ROUTES.PROFILE, icon: <UserRound /> },
];

export const MainSidebar = () => {
    const { pathname } = useLocation();
    const navigate = useNavigate();
    const isMobile = useIsMobile();
    const { closeMobileSidebar } = useSidebar();
    const { user } = useAuthStatus();
    const allowed = ITEMS.filter((item) => !item.permission || user?.permissions?.includes(item.permission));

    const entry = (item: Item, child = false) => (
        <Button
            key={`${item.name}-${item.path}`}
            variant={pathname === item.path && !item.children ? "secondary" : "ghost"}
            data-testid={`nav-${item.name.toLowerCase().replace(" ", "-")}`}
            title={item.name}
            onClick={() => { navigate(item.path); if (isMobile) closeMobileSidebar(); }}
            className={cn("h-9 w-full justify-start gap-3 overflow-hidden px-1.5 text-muted-foreground [&_svg]:size-4 [&_svg]:shrink-0", child && "text-xs")}
        >
            {item.icon}
            <span className={isMobile ? "" : "whitespace-nowrap opacity-0 transition-opacity duration-200 group-hover/sidebar:opacity-100"}>{item.name}</span>
        </Button>
    );

    return (
        <Sidebar.Content className={isMobile ? "items-stretch gap-1 px-4 pt-10" : "gap-1 px-1 pt-3"}>
            {allowed.map((item) => (
                <div key={item.name} className="w-full">
                    {entry(item)}
                    {item.children && (isMobile || pathname.startsWith(item.path)) && (
                        <div className="ml-3 border-l border-border/60 pl-1">{item.children.map((c) => entry(c, true))}</div>
                    )}
                </div>
            ))}
        </Sidebar.Content>
    );
};
