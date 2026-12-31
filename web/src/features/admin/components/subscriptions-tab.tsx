/** UIX VIEW - every organizer's subscription, payments and delays. */
import { useState } from "react";
import { useSubscriptionAction } from "@/features/subscription/hooks/useSubscription";
import { SubscriptionService } from "@/features/subscription/services/subscription.service";
import { StatCard } from "@/shared/components/common/stat-card";
import { Button } from "@/shared/components/ui/button";
import { money } from "@/shared/utils/error-message";
import { useAdminData } from "../hooks/useAdmin";

const date = (value: string | null) => value ? new Date(value).toLocaleDateString() : "—";

export const Subscriptions = () => {
    const rows = useAdminData(["subscriptions"], () => SubscriptionService.getAll()).data ?? [];
    const action = useSubscriptionAction();
    const [price, setPrice] = useState("");

    return (
        <>
            <div className="grid grid-cols-2 gap-3 md:grid-cols-4">
                <StatCard label="Active subscriptions" value={rows.filter((r) => r.status === "ACTIVE").length} />
                <StatCard label="Overdue" value={rows.filter((r) => ["PAST_DUE", "GRACE_PERIOD", "SUSPENDED"].includes(r.status)).length} />
                <StatCard label="Free trial" value={rows.filter((r) => r.status === "TRIAL").length} />
                <StatCard label="Subscription revenue" value={money(rows.reduce((sum, r) => sum + r.paid, 0), "RON")} />
            </div>
            <form className="flex flex-wrap gap-2" onSubmit={(e) => { e.preventDefault(); action.mutate(() => SubscriptionService.setPrice(price)); setPrice(""); }}>
                <input aria-label="New monthly price" type="number" min="0.01" step="0.01" required placeholder="New monthly price (RON)"
                    className="h-10 rounded-md border bg-card px-3 text-sm" value={price} onChange={(e) => setPrice(e.target.value)} />
                <Button type="submit" variant="outline">Change price</Button>
            </form>
            <div className="section-block overflow-x-auto">
                <table className="w-full text-left text-sm">
                    <thead className="bg-muted/50"><tr><th className="p-3">Organizer</th><th className="p-3">Status</th><th className="p-3">Last payment</th><th className="p-3">Next payment</th><th className="p-3">Days overdue</th><th className="p-3">Paid</th><th className="p-3" /></tr></thead>
                    <tbody>
                        {rows.map((r) => (
                            <tr key={r.organizerId} className="border-t">
                                <td className="p-3">{r.name}<span className="block text-xs text-muted-foreground">{r.email}</span></td>
                                <td className="p-3">{r.status.replace("_", " ")}</td><td className="p-3">{date(r.lastPaymentAt)}</td>
                                <td className="p-3">{date(r.periodEnd)}</td><td className="p-3">{r.daysOverdue}</td><td className="p-3">{money(r.paid, "RON")}</td>
                                <td className="p-3 text-right">
                                    {r.periodEnd && (
                                        <Button size="sm" variant="outline" disabled={action.isPending} title="Demo: end the period 11 days ago"
                                            onClick={() => action.mutate(() => SubscriptionService.simulateOverdue(r.organizerId, 11))}>Simulate non-payment</Button>
                                    )}
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>
        </>
    );
};
