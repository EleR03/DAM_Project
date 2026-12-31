/** UIX VIEW - the organizer's plan, payment (demo) and invoices. */
import { Button } from "@/shared/components/ui/button";
import { money } from "@/shared/utils/error-message";
import { useMySubscription, useSubscriptionAction } from "./hooks/useSubscription";
import { SubscriptionService } from "./services/subscription.service";
import type { SubscriptionStatus } from "./types/subscription.types";

const TEXT: Record<SubscriptionStatus, string> = {
    TRIAL: "Free trial: you can publish your first event at no cost.",
    ACTIVE: "Your subscription is active.",
    PAST_DUE: "Payment is due. You have a few days before the grace period.",
    GRACE_PERIOD: "Grace period: pay now, or publishing will be suspended.",
    SUSPENDED: "Suspended for non-payment: you cannot publish new events.",
    CANCELLED: "Your subscription was cancelled.",
    EXPIRED: "Your free event is used. Subscribe to publish more events.",
};

const date = (value: string) => new Date(value).toLocaleDateString();

const SubscriptionPage = () => {
    const { data, isPending, isError } = useMySubscription();
    const action = useSubscriptionAction();

    if (isPending) return <p className="empty-state">Loading...</p>;
    if (isError) return <p role="alert" className="empty-state">The subscription could not be loaded.</p>;

    return (
        <section className="page-panel mx-auto w-full max-w-3xl">
            <h1 className="page-title">Subscription</h1>
            <div className="section-block space-y-2 p-5">
                <p data-testid="subscription-status" className="text-lg font-semibold text-brand">{data.status.replace("_", " ")}</p>
                <p className="text-sm">{TEXT[data.status]}</p>
                {data.periodEnd && (
                    <p className="page-subtitle">
                        Current period ends on {date(data.periodEnd)}
                        {data.daysOverdue > 0 && ` · ${data.daysOverdue} days overdue`}
                        {data.cancelAtPeriodEnd && " · will not be renewed"}
                    </p>
                )}
            </div>
            <div className="grid gap-3 sm:grid-cols-2">
                <div className="section-block space-y-1 p-5">
                    <h2 className="font-semibold">Free trial</h2>
                    <p className="text-2xl font-semibold">{money(0, data.currency)}</p>
                    <p className="page-subtitle">One published event.</p>
                </div>
                <div className="section-block space-y-2 p-5">
                    <h2 className="font-semibold">Monthly</h2>
                    <p className="text-2xl font-semibold">{money(data.price, data.currency)} <span className="text-sm font-normal">/ 30 days</span></p>
                    <p className="page-subtitle">Unlimited published events.</p>
                    {data.simulator
                        ? <Button data-testid="pay-subscription" disabled={action.isPending} onClick={() => action.mutate(SubscriptionService.pay.bind(SubscriptionService))}>
                            {data.status === "ACTIVE" ? "Extend (demo payment)" : "Subscribe (demo payment)"}
                        </Button>
                        : <p className="page-subtitle">Online payment is not available yet.</p>}
                    {data.status === "ACTIVE" && (
                        <Button variant="outline" disabled={action.isPending} onClick={() => action.mutate(() => SubscriptionService.setCancel(!data.cancelAtPeriodEnd))}>
                            {data.cancelAtPeriodEnd ? "Keep my subscription" : "Cancel at period end"}
                        </Button>
                    )}
                </div>
            </div>
            <div className="section-block overflow-x-auto p-4">
                <h2 className="mb-2 font-semibold">Payments</h2>
                {data.payments.length === 0 ? <p className="page-subtitle">No payments yet.</p> : (
                    <table className="w-full text-left text-sm">
                        <thead><tr><th>Number</th><th>Paid on</th><th>Period</th><th>Amount</th></tr></thead>
                        <tbody>
                            {data.payments.map((p) => (
                                <tr key={p.paymentId} className="border-t"><td className="py-1">SUB-{p.paymentId}</td><td>{date(p.paidAt)}</td>
                                    <td>{date(p.periodStart)} – {date(p.periodEnd)}</td><td>{money(p.amount, p.currency)}</td></tr>
                            ))}
                        </tbody>
                    </table>
                )}
            </div>
        </section>
    );
};

export const Component = SubscriptionPage;
