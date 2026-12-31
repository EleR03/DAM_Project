import { useAuthStatus } from "@/features/auth/hooks";
/** UIX VIEW - the bell in the header. */
import { useState } from "react";
import { Bell } from "lucide-react";
import { Link } from "react-router-dom";
import { Button } from "@/shared/components/ui/button";
import { ROUTES } from "@/shared/constants";
import { useNotifications } from "./hooks/useNotifications";

export const NotificationsMenu = () => {
    const [open, setOpen] = useState(false);
    const { list, readAll, unread } = useNotifications();
    const isParticipant = useAuthStatus().user?.role === "PARTICIPANT";

    return (
        <div className="relative">
            <Button variant="outline" size="icon" data-testid="bell" aria-expanded={open} aria-label={`Notifications, ${unread} unread`} onClick={() => setOpen(!open)}>
                <Bell />
                {unread > 0 && <span className="absolute -right-1 -top-1 rounded-full bg-destructive px-1.5 text-[10px] text-white">{unread}</span>}
            </Button>
            {open && (
                <div className="absolute right-0 z-50 mt-2 max-h-96 w-80 max-w-[85vw] overflow-y-auto rounded-xl border bg-card p-3 shadow-lg">
                    <div className="mb-2 flex items-center justify-between">
                        <p className="font-semibold">Notifications</p>
                        <Button variant="ghost" size="sm" disabled={!unread} onClick={() => readAll.mutate()}>Mark all read</Button>
                    </div>
                    {!list.data?.length && <p className="page-subtitle">Nothing yet. {isParticipant && <>Choose categories in your <Link className="text-brand underline" to={ROUTES.PROFILE} onClick={() => setOpen(false)}>profile</Link>.</>}</p>}
                    {list.data?.map((n) => (
                        <Link key={n.notificationId} to={n.link ?? `/events/${n.eventId}`} onClick={() => setOpen(false)} className="block border-t py-2 text-sm hover:bg-muted/50">
                            <span className={n.readAt ? "" : "font-semibold"}>{n.message}</span>
                            <span className="block text-xs text-muted-foreground">{new Date(n.createdAt).toLocaleString()}</span>
                        </Link>
                    ))}
                </div>
            )}
        </div>
    );
};
