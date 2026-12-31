/** UIX VIEW - one event: occupancy, seat map, attendees and ticket validation at the entrance. */
import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useParams } from "react-router-dom";
import { toast } from "sonner";
import { SeatMap } from "@/features/ticketing/components/seat-map";
import { useSeatMap } from "@/features/ticketing/hooks/useTicketing";
import { StatCard } from "@/shared/components/common/stat-card";
import { Button } from "@/shared/components/ui/button";
import { inputClass } from "@/shared/constants/categories";
import { errorMessage, money } from "@/shared/utils/error-message";
import { OrganizerService } from "./services/organizer.service";

const EventReportPage = () => {
    const eventId = Number(useParams().eventId);
    const queryClient = useQueryClient();
    const report = useQuery({ queryKey: ["report", eventId], queryFn: () => OrganizerService.getReport(eventId), staleTime: 0, refetchInterval: 15_000 });
    const attendees = useQuery({ queryKey: ["attendees", eventId], queryFn: () => OrganizerService.getAttendees(eventId), staleTime: 0 });
    const map = useSeatMap(eventId);
    const [token, setToken] = useState("");
    const validate = useMutation({
        mutationFn: () => OrganizerService.validateTicket(eventId, token.trim()),
        onSuccess: (view) => {
            if (view.result === "VALID") toast.success(`Valid ticket, seat ${view.seatLabel}`);
            else toast.error(view.result.replace("_", " "));
            setToken("");
            queryClient.invalidateQueries();
        },
        onError: (error) => { toast.error(errorMessage(error, "Validation failed.")); },
    });

    if (report.isError) return <p role="alert" className="empty-state">You cannot see this report.</p>;
    if (!report.data) return <p className="empty-state">Loading...</p>;
    const r = report.data;

    return (
        <section className="page-panel">
            <h1 className="page-title">{r.title}</h1>
            <div className="grid grid-cols-2 gap-3 md:grid-cols-3">
                <StatCard label="Occupancy" value={`${r.occupancyRate}%`} />
                <StatCard label="Sold" value={`${r.soldSeats} / ${r.capacity}`} />
                <StatCard label="Held now" value={r.heldSeats} />
                <StatCard label="Available" value={r.availableSeats} />
                <StatCard label="Checked in" value={r.scannedTickets} />
                <StatCard label="Gross revenue" value={money(r.grossRevenue, "RON")} />
            </div>
            <h2 className="text-lg font-semibold">Seats (grey = taken)</h2>
            {map.data && <SeatMap map={map.data} selected={[]} onToggle={() => undefined} />}
            <form className="section-block flex flex-wrap gap-2 p-4" onSubmit={(e) => { e.preventDefault(); validate.mutate(); }}>
                <h2 className="w-full font-semibold">Validate a ticket</h2>
                <input aria-label="Ticket validation token" placeholder="Token from the QR code" required className={`${inputClass} max-w-md`} value={token} onChange={(e) => setToken(e.target.value)} />
                <Button type="submit" disabled={validate.isPending}>Validate</Button>
            </form>
            <div className="section-block overflow-x-auto p-4">
                <h2 className="mb-2 font-semibold">Attendees ({attendees.data?.length ?? 0})</h2>
                <table className="w-full text-left text-sm">
                    <thead><tr><th>Seat</th><th>Name</th><th>Email</th><th>Ticket</th><th>Status</th></tr></thead>
                    <tbody>
                        {attendees.data?.map((a, i) => (
                            <tr key={`${a.seatLabel}-${i}`} className="border-t"><td>{a.seatLabel}</td><td>{a.firstName} {a.lastName}</td><td>{a.email}</td><td>{a.ticketTypeName}</td><td>{a.status}</td></tr>
                        ))}
                    </tbody>
                </table>
            </div>
        </section>
    );
};

export const Component = EventReportPage;
