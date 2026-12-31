import { useEffect, useState } from "react";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { useNavigate, useParams } from "react-router-dom";
import { toast } from "sonner";
import { useAuthStatus } from "@/features/auth/hooks";
import { Heart } from "lucide-react";
import { EventImage } from "@/shared/components/common/event-image";
import { Button } from "@/shared/components/ui/button";
import { CATEGORIES } from "@/shared/constants/categories";
import { errorMessage, money } from "@/shared/utils/error-message";
import { SeatMap } from "./components/seat-map";
import { useSeatMap } from "./hooks/useTicketing";
import { TicketingService } from "./services/ticketing.service";
import type { SeatDto } from "./types/ticketing.types";

const MAX_SEATS = 8; // the same limit is enforced by the server

const SeatMapPage = () => {
    const eventId = Number(useParams().eventId);
    const navigate = useNavigate();
    const queryClient = useQueryClient();
    const { user } = useAuthStatus();
    const { data: map, isPending, isError } = useSeatMap(eventId);
    const [selected, setSelected] = useState<number[]>([]);
    const reserve = useMutation({
        mutationFn: (ids: number[]) => TicketingService.reserve(eventId, ids),
        onSuccess: (orderId) => navigate(`/checkout/${orderId}`),
        onError: (error) => {
            toast.error(errorMessage(error, "The seats could not be reserved."));
            setSelected([]);
            queryClient.invalidateQueries({ queryKey: ["seatmap", eventId] });
        },
    });

    const favorite = useMutation({
        mutationFn: (value: boolean) => TicketingService.setFavorite(eventId, value),
        onSuccess: () => queryClient.invalidateQueries({ queryKey: ["seatmap", eventId] }),
        onError: (error) => { toast.error(errorMessage(error, "Could not update favorites.")); },
    });
    const isBuyer = user?.permissions.includes("EVENT_FAVORITE") ?? false;
    const published = map?.status === "PUBLISHED" && isBuyer;

    useEffect(() => {
        if (published) TicketingService.recordView(eventId)
            .then(() => queryClient.invalidateQueries({ queryKey: ["history"] }))
            .catch(() => undefined); // the history is not essential for buying
    }, [eventId, published, queryClient]);

    if (isPending) return <p className="empty-state">Loading...</p>;
    if (isError) return <p role="alert" className="empty-state">The hall could not be loaded.</p>;

    const chosen = map.seats.filter((s) => selected.includes(s.eventSeatId) && s.status === "AVAILABLE");
    const canBuy = user?.permissions.includes("TICKET_CREATE");

    const toggle = (seat: SeatDto) => {
        if (selected.includes(seat.eventSeatId)) setSelected(selected.filter((id) => id !== seat.eventSeatId));
        else if (selected.length >= MAX_SEATS) toast.error(`You can choose at most ${MAX_SEATS} seats.`);
        else setSelected([...selected, seat.eventSeatId]);
    };

    return (
        <section className="page-panel">
            <div className="section-block flex flex-wrap gap-4 p-4">
                <EventImage eventId={eventId} title={map.title} className="h-56 w-40" />
                <div className="min-w-0 flex-1 space-y-2">
                    <h1 className="page-title">{map.title}</h1>
                    <p className="page-subtitle">{CATEGORIES[map.category]} · {map.venueName}, {map.city} · {map.hallName} · {new Date(map.startAt).toLocaleString()}</p>
                    <p data-testid="about" className="text-sm whitespace-pre-line">{map.about || "No description yet."}</p>
                    {isBuyer && (
                    <Button variant="outline" size="sm" aria-pressed={map.favorite} disabled={favorite.isPending} onClick={() => favorite.mutate(!map.favorite)}>
                        <Heart className={map.favorite ? "fill-current text-brand" : ""} /> {map.favorite ? "Saved" : "Save to favorites"}
                    </Button>
                    )}
                </div>
            </div>
            <SeatMap map={map} selected={selected} onToggle={canBuy ? toggle : () => undefined} />
            {!canBuy ? <p className="section-block p-4 text-sm">You can follow this event, but only participant accounts can buy tickets.</p> : (
            <div className="section-block sticky bottom-0 flex flex-wrap items-center justify-between gap-3 p-4">
                <p aria-live="polite" data-testid="selection">
                    {chosen.length === 0 ? "Choose your seats."
                        : `${chosen.map((s) => s.label).join(", ")} · ${money(chosen.reduce((sum, s) => sum + s.price, 0), map.currency)}`}
                </p>
                {canBuy ? (
                    <Button data-testid="reserve" disabled={chosen.length === 0 || reserve.isPending}
                        onClick={() => reserve.mutate(chosen.map((s) => s.eventSeatId))}>
                        Continue
                    </Button>
                ) : null}
            </div>
            )}
        </section>
    );
};

export const Component = SeatMapPage;
