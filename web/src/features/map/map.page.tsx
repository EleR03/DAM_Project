/** UIX VIEW - venues of Iași and published events as coloured dots, centred on Iași. */
import { useMemo, useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { Link } from "react-router-dom";
import { TicketingService } from "@/features/ticketing/services/ticketing.service";
import { CATEGORIES, CATEGORY_COLORS } from "@/shared/constants/categories";
import { VenueMap } from "./components/venue-map";
import type { VenuePoint } from "./types/venue.types";

const same = (a: string, b: string) => a.trim().toLowerCase() === b.trim().toLowerCase();

const MapPage = () => {
    const { data = [] } = useQuery({ queryKey: ["pins"], queryFn: () => TicketingService.getPins(), staleTime: 0 });
    const [selected, setSelected] = useState<VenuePoint | null>(null);

    // one dot for every venue with published events, coloured by the category of its first event
    const eventVenues = useMemo<VenuePoint[]>(() => [...new Map(data.map((p) => [p.venueName, {
        id: `event-${p.eventId}`, name: p.venueName, address: p.city, category: p.category ?? "OTHER",
        latitude: p.latitude, longitude: p.longitude,
    } satisfies VenuePoint])).values()], [data]);
    const events = selected ? data.filter((p) => same(p.venueName, selected.name)) : data;

    return (
        <section className="flex h-full min-h-[36rem] flex-col gap-3 p-3 md:flex-row">
            <aside className="flex max-h-64 flex-col gap-2 overflow-y-auto md:max-h-none md:w-72">
                <h1 className="page-title">Map</h1>
                {selected && (
                    <div data-testid="venue-info" className="section-block p-3 text-sm">
                        <p className="flex items-center gap-2 font-semibold">
                            <span className="size-2.5 rounded-full" style={{ background: CATEGORY_COLORS[selected.category] }} />{selected.name}
                        </p>
                        <p className="text-muted-foreground">{CATEGORIES[selected.category]}{selected.address && ` · ${selected.address}`}</p>
                        <button type="button" className="text-brand hover:underline" onClick={() => setSelected(null)}>Show all events</button>
                    </div>
                )}
                {events.length === 0 && <p className="page-subtitle">{selected ? "No published event at this venue." : "No published event yet."}</p>}
                {events.map((p) => (
                    <div key={p.eventId} className="section-block p-3 text-sm">
                        <p className="font-semibold">{p.title}</p>
                        <p className="text-muted-foreground">{p.venueName} · {new Date(p.startAt).toLocaleDateString()}</p>
                        <Link className="text-brand hover:underline" to={`/events/${p.eventId}`}>Details</Link>
                    </div>
                ))}
            </aside>
            <div className="flex min-h-[28rem] flex-1 flex-col">
                <VenueMap extra={eventVenues} onSelect={setSelected} className="min-h-80 flex-1" />
            </div>
        </section>
    );
};

export const Component = MapPage;
