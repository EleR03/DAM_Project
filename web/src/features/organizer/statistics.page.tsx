/** UIX VIEW - figures over all the organizer's events; a click opens one event. */
import { useQuery } from "@tanstack/react-query";
import { Link } from "react-router-dom";
import { StatCard } from "@/shared/components/common/stat-card";
import { money } from "@/shared/utils/error-message";
import { OrganizerService } from "./services/organizer.service";

const StatisticsPage = () => {
    const { data = [], isPending } = useQuery({ queryKey: ["statistics"], queryFn: () => OrganizerService.getStatistics(), staleTime: 0 });
    const active = data.filter((e) => e.status === "PUBLISHED" || e.status === "COMPLETED");
    const sold = data.reduce((sum, e) => sum + e.sold, 0);
    const seats = active.reduce((sum, e) => sum + e.capacity, 0);

    return (
        <section className="page-panel">
            <h1 className="page-title">Statistics</h1>
            <div className="grid grid-cols-2 gap-3 md:grid-cols-4">
                <StatCard label="Events" value={data.length} />
                <StatCard label="Tickets sold" value={sold} />
                <StatCard label="Gross revenue" value={money(data.reduce((sum, e) => sum + (e.revenue ?? 0), 0), "RON")} />
                <StatCard label="Average occupancy" value={`${seats ? Math.round((active.reduce((sum, e) => sum + e.sold, 0) / seats) * 100) : 0}%`} />
            </div>
            {isPending ? <p className="empty-state">Loading...</p> : data.length === 0 ? <p className="empty-state">No events yet.</p> : data.map((event) => (
                <Link key={event.eventId} to={`/organizer/events/${event.eventId}`} data-testid="stat-row" className="section-block block space-y-2 p-4 hover:border-brand">
                    <p className="flex justify-between gap-3"><span className="font-semibold">{event.title}</span><span className="text-sm">{event.status}</span></p>
                    <div className="h-2 overflow-hidden rounded-full bg-muted">
                        <div className="h-full bg-brand" style={{ width: `${event.capacity ? (event.sold / event.capacity) * 100 : 0}%` }} />
                    </div>
                    <p className="page-subtitle">{event.sold} / {event.capacity} seats sold · {money(event.revenue ?? 0, "RON")}</p>
                </Link>
            ))}
        </section>
    );
};

export const Component = StatisticsPage;
