/** UIX VIEW - halls created from ready-made models, placed on the map. */
import { useState } from "react";
import { useAuthStatus } from "@/features/auth/hooks";
import { toast } from "sonner";
import { VenueMap } from "@/features/map/components/venue-map";
import { VenueService } from "@/features/map/services/venue.service";
import { Button } from "@/shared/components/ui/button";
import { inputClass } from "@/shared/constants/categories";
import { useOrganizer } from "./hooks/useOrganizer";

const EMPTY = { venueName: "", city: "Iași", hallName: "", model: "STANDARD", address: "", latitude: null as number | null, longitude: null as number | null };

const HallsPage = () => {
    const { user } = useAuthStatus();
    const { halls, models, createHall } = useOrganizer(user!.id);
    const [hall, setHall] = useState(EMPTY);
    const model = models.data?.find((m) => m.name === hall.model);

    /** Fills the address of the chosen point, unless another point was chosen meanwhile. */
    const fillAddress = async (latitude: number, longitude: number) => {
        try {
            const address = await VenueService.findStreet(latitude, longitude);
            setHall((current) => current.latitude === latitude && current.longitude === longitude ? { ...current, address } : current);
        } catch {
            toast.error("The address could not be found; type it by hand.");
        }
    };

    const field = (name: "venueName" | "city" | "hallName" | "address", label: string, required = true) => (
        <label className="space-y-1 text-sm">
            <span>{label}</span>
            <input name={name} required={required} className={inputClass} value={hall[name]} onChange={(e) => setHall({ ...hall, [name]: e.target.value })} />
        </label>
    );

    return (
        <section className="page-panel">
            <h1 className="page-title">Halls</h1>
            <form data-testid="hall-form" className="section-block grid gap-3 p-4 md:grid-cols-2"
                onSubmit={(e) => { e.preventDefault(); createHall.mutate(hall); }}>
                <h2 className="font-semibold md:col-span-2">New hall</h2>
                {field("venueName", "Venue")}
                {field("city", "City")}
                {field("hallName", "Hall name")}
                {field("address", "Address (optional)", false)}
                <label className="space-y-1 text-sm">
                    <span>Hall model</span>
                    <select name="model" className={inputClass} value={hall.model} onChange={(e) => setHall({ ...hall, model: e.target.value })}>
                        {models.data?.map((m) => <option key={m.name} value={m.name}>{m.name} ({m.rows * m.seatsPerRow} seats)</option>)}
                    </select>
                </label>
                {model && (
                    <div aria-label={`Preview: ${model.rows} rows of ${model.seatsPerRow} seats`} role="img" className="mx-auto space-y-0.5 md:col-span-2">
                        {Array.from({ length: model.rows }, (_, r) => (
                            <div key={r} className="flex gap-0.5">
                                {Array.from({ length: model.seatsPerRow }, (_, n) => (
                                    <span key={n} className={`size-1.5 rounded-[1px] ${r >= model.rows - model.vipRows ? "bg-amber-500" : "bg-brand/60"} ${model.aisles.includes(n + 1) ? "mr-2" : ""}`} />
                                ))}
                            </div>
                        ))}
                    </div>
                )}
                <div className="space-y-2 text-sm md:col-span-2">
                    <p>Click a dot to fill in the venue, search above the map, or click the map to place the pin
                        {hall.latitude !== null && `: ${hall.latitude}, ${hall.longitude}`}</p>
                    <VenueMap className="h-96"
                        picked={hall.latitude === null ? null : { latitude: hall.latitude, longitude: hall.longitude!, label: hall.venueName || "Venue" }}
                        onSelect={(venue) => {
                            setHall((current) => ({
                                ...current, venueName: venue.name, city: "Iași", address: venue.address,
                                latitude: venue.latitude, longitude: venue.longitude,
                            }));
                            if (!venue.address) void fillAddress(venue.latitude, venue.longitude);
                        }}
                        onMapClick={(latitude, longitude) => {
                            setHall((current) => ({ ...current, address: "", latitude, longitude }));
                            void fillAddress(latitude, longitude);
                        }} />
                </div>
                <Button type="submit" disabled={createHall.isPending}>Create hall</Button>
            </form>
            <h2 className="text-lg font-semibold">Existing halls</h2>
            {halls.data?.map((h) => <p key={h.hallId} className="section-block p-3 text-sm">{h.venueName}, {h.city} · {h.name} · {h.capacity} seats</p>)}
        </section>
    );
};

export const Component = HallsPage;
