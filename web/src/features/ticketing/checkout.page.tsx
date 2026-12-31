import { useEffect, useState } from "react";
import { useMutation } from "@tanstack/react-query";
import { useNavigate, useParams } from "react-router-dom";
import { toast } from "sonner";
import { Button } from "@/shared/components/ui/button";
import { ROUTES } from "@/shared/constants";
import { errorMessage, money } from "@/shared/utils/error-message";
import { useOrder } from "./hooks/useTicketing";
import { TicketingService } from "./services/ticketing.service";

/** Seconds left of the 10 minute hold, based on the value computed by the server. */
const useCountdown = (seconds: number | undefined, receivedAt: number) => {
    const [now, setNow] = useState(Date.now());
    useEffect(() => {
        const timer = setInterval(() => setNow(Date.now()), 1000);
        return () => clearInterval(timer);
    }, []);
    return Math.max(0, Math.round((seconds ?? 0) - Math.max(0, now - receivedAt) / 1000));
};

const CheckoutPage = () => {
    const orderId = Number(useParams().orderId);
    const navigate = useNavigate();
    const { data: order, isPending, isError, dataUpdatedAt } = useOrder(orderId);
    const left = useCountdown(order?.remainingSeconds, dataUpdatedAt);
    const onError = (error: unknown) => { toast.error(errorMessage(error, "The operation failed.")); };
    const pay = useMutation({
        mutationFn: () => TicketingService.simulatePayment(orderId),
        onSuccess: () => { toast.success("Payment confirmed."); navigate(ROUTES.TICKETS); },
        onError,
    });
    const cancel = useMutation({
        mutationFn: () => TicketingService.cancelOrder(orderId),
        onSuccess: () => navigate(ROUTES.EVENTS),
        onError,
    });

    if (isPending) return <p className="empty-state">Loading...</p>;
    if (isError) return <p role="alert" className="empty-state">The order could not be loaded.</p>;

    const open = order.status === "PENDING" && left > 0;

    return (
        <section className="page-panel">
            <h1 className="page-title">Checkout</h1>
            <div className="section-block space-y-3 p-4">
                <p role="timer" className="font-semibold text-brand">
                    {open ? `Seats reserved for ${Math.floor(left / 60)}:${String(left % 60).padStart(2, "0")}` : "This order is no longer open."}
                </p>
                <ul className="space-y-1 text-sm">
                    {order.items.map((item) => (
                        <li key={item.seatLabel} className="flex justify-between">
                            <span>Seat {item.seatLabel} · {item.ticketTypeName}</span><span>{money(item.price, order.currency)}</span>
                        </li>
                    ))}
                </ul>
                <p className="flex justify-between border-t pt-2 font-semibold"><span>Total</span><span>{money(order.total, order.currency)}</span></p>
                {order.simulator
                    ? <p className="page-subtitle">Demo payment: no card is needed and no money is taken.</p>
                    : <p className="page-subtitle">Online payment is not available yet.</p>}
                <div className="flex gap-2">
                    {order.simulator && <Button data-testid="pay" disabled={!open || pay.isPending} onClick={() => pay.mutate()}>Pay (demo)</Button>}
                    <Button variant="outline" disabled={!open || cancel.isPending} onClick={() => cancel.mutate()}>Cancel</Button>
                </div>
            </div>
        </section>
    );
};

export const Component = CheckoutPage;
