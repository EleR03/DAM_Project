/** UIX VIEW - the numbers shown on the profile of an organizer or administrator. */
import { useQuery } from "@tanstack/react-query";
import { Link } from "react-router-dom";
import { AdminService } from "@/features/admin/services/admin.service";
import { OrganizerService } from "@/features/organizer/services/organizer.service";
import { StatCard } from "@/shared/components/common/stat-card";
import { ROUTES } from "@/shared/constants";
import { money } from "@/shared/utils/error-message";

export const OrganizerStats = () => {
    const events = useQuery({ queryKey: ["statistics"], queryFn: () => OrganizerService.getStatistics(), staleTime: 0 }).data ?? [];
    const sales = useQuery({ queryKey: ["sales"], queryFn: () => OrganizerService.getSales(), staleTime: 0 }).data ?? [];

    return (
        <>
            <div className="grid grid-cols-2 gap-3 md:grid-cols-4">
                <StatCard label="Published events" value={events.filter((e) => e.status === "PUBLISHED" || e.status === "COMPLETED").length} />
                <StatCard label="Completed orders" value={sales.length} />
                <StatCard label="Tickets sold" value={sales.reduce((sum, s) => sum + s.tickets, 0)} />
                <StatCard label="Revenue" value={money(sales.reduce((sum, s) => sum + s.total, 0), "RON")} />
            </div>
            <div className="section-block overflow-x-auto p-4">
                <h2 className="mb-2 font-semibold">Completed orders</h2>
                {sales.length === 0 ? <p className="page-subtitle">No order has been paid yet.</p> : (
                    <table data-testid="sales" className="w-full text-left text-sm">
                        <thead><tr><th>Order</th><th>Event</th><th>Buyer</th><th>Tickets</th><th>Total</th><th>Date</th></tr></thead>
                        <tbody>
                            {sales.map((s) => (
                                <tr key={s.orderId} className="border-t">
                                    <td className="py-1">#{s.orderId}</td><td>{s.title}</td><td>{s.firstName} {s.lastName}</td><td>{s.tickets}</td>
                                    <td>{money(s.total, s.currency)}</td><td>{new Date(s.createdAt).toLocaleDateString()}</td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                )}
                <Link className="mt-2 inline-block text-sm text-brand underline" to={ROUTES.STATISTICS}>Statistics per event</Link>
            </div>
        </>
    );
};

const LABELS: Record<string, string> = {
    participants: "Participants", organizers: "Organizers", activeUsers: "Active users",
    suspendedUsers: "Suspended users", pendingRequests: "Pending requests",
};

export const AdminStats = () => {
    const data = useQuery({ queryKey: ["admin", "dashboard"], queryFn: () => AdminService.getDashboard(), staleTime: 0 }).data ?? {};

    return (
        <>
            <div className="grid grid-cols-2 gap-3 md:grid-cols-5">
                {Object.entries(LABELS).map(([key, label]) => <StatCard key={key} label={label} value={data[key] ?? 0} />)}
            </div>
            <Link className="text-sm text-brand underline" to={ROUTES.ADMIN}>Open administration</Link>
        </>
    );
};
