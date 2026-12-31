/** UIX VIEW - search box above, coloured dots below: a dot fills the box, a search drops the pin. */
import { useMemo, useState } from "react";
import { toast } from "sonner";
import { LocationMap, type MapPin } from "@/shared/components/common/location-map";
import { Button } from "@/shared/components/ui/button";
import { CATEGORIES, CATEGORY_COLORS, inputClass, type Category } from "@/shared/constants/categories";
import { useVenues } from "../hooks/useVenues";
import { VenueService } from "../services/venue.service";
import type { VenuePoint } from "../types/venue.types";

const plain = (text: string) => text.normalize("NFD").replace(/\p{Diacritic}/gu, "").toLowerCase();

interface VenueMapProps {
    /** Extra dots (for example published events), drawn like the venues. */
    extra?: VenuePoint[];
    onSelect: (venue: VenuePoint) => void;
    onMapClick?: (latitude: number, longitude: number) => void;
    /** A point chosen by clicking the map. */
    picked?: MapPin | null;
    className?: string;
}

export const VenueMap = ({ extra, onSelect, onMapClick, picked, className = "h-80" }: VenueMapProps) => {
    const venues = useVenues();
    const [text, setText] = useState("");
    const [hidden, setHidden] = useState<Category[]>([]);
    const [selected, setSelected] = useState<VenuePoint | null>(null);
    const [open, setOpen] = useState(false);
    const [searching, setSearching] = useState(false);

    const all = useMemo(() => [...(venues.data ?? []), ...(extra ?? [])], [venues.data, extra]);
    const matches = text.trim() ? all.filter((v) => plain(v.name).includes(plain(text.trim()))).slice(0, 6) : [];

    const choose = (venue: VenuePoint) => {
        setSelected(venue);
        setText(venue.name);
        setOpen(false);
        onSelect(venue);
    };

    const search = async () => {
        if (!text.trim()) return;
        if (matches.length) return choose(matches[0]);
        setSearching(true);
        try {
            const found = await VenueService.findAddress(text.trim());
            if (found) choose(found);
            else toast.error("Nothing found in Iași for this search.");
        } catch {
            toast.error("The address search is not available right now.");
        } finally {
            setSearching(false);
        }
    };

    const pins = useMemo<MapPin[]>(() => {
        const dots: MapPin[] = all.filter((v) => !hidden.includes(v.category)).map((v) => ({
            id: v.id, latitude: v.latitude, longitude: v.longitude, label: v.name, color: CATEGORY_COLORS[v.category],
        }));
        if (selected) dots.push({ id: "selected", latitude: selected.latitude, longitude: selected.longitude, label: selected.name });
        else if (picked) dots.push(picked);
        return dots;
    }, [all, hidden, selected, picked]);

    const focus = useMemo(() => selected ? { latitude: selected.latitude, longitude: selected.longitude, label: selected.name } : null, [selected]);

    return (
        <div className="flex min-h-0 flex-1 flex-col gap-2">
            <div className="relative">
                <div className="flex gap-2">
                    <input aria-label="Search a venue or address" placeholder="Search a venue or address in Iași" className={inputClass} value={text}
                        onChange={(e) => { setText(e.target.value); setOpen(true); }}
                        onKeyDown={(e) => { if (e.key === "Enter") { e.preventDefault(); void search(); } }} />
                    <Button type="button" variant="outline" disabled={searching} onClick={() => void search()}>Search</Button>
                </div>
                {open && matches.length > 0 && (
                    <ul className="absolute z-20 mt-1 w-full overflow-hidden rounded-md border bg-card text-sm shadow-lg">
                        {matches.map((v) => (
                            <li key={v.id}><button type="button" className="flex w-full items-center gap-2 px-3 py-2 text-left hover:bg-muted" onClick={() => choose(v)}>
                                <span className="size-2.5 rounded-full" style={{ background: CATEGORY_COLORS[v.category] }} />{v.name}
                            </button></li>
                        ))}
                    </ul>
                )}
            </div>
            <div className="flex flex-wrap gap-2" role="group" aria-label="Venue categories">
                {(Object.keys(CATEGORIES) as Category[]).filter((key) => all.some((v) => v.category === key)).map((key) => (
                    <button key={key} type="button" aria-pressed={!hidden.includes(key)}
                        onClick={() => setHidden(hidden.includes(key) ? hidden.filter((k) => k !== key) : [...hidden, key])}
                        className={`flex items-center gap-1.5 rounded-full border bg-card px-3 py-1 text-xs ${hidden.includes(key) ? "opacity-40" : ""}`}>
                        <span className="size-2.5 rounded-full" style={{ background: CATEGORY_COLORS[key] }} />{CATEGORIES[key]}
                    </button>
                ))}
                {venues.isPending && <span className="page-subtitle">Loading venues...</span>}
            </div>
            <LocationMap pins={pins} focus={focus} className={className}
                onPinClick={(pin) => { const venue = all.find((v) => v.id === pin.id); if (venue) choose(venue); }}
                onPick={onMapClick && ((latitude, longitude) => { setSelected(null); onMapClick(latitude, longitude); })} />
        </div>
    );
};
