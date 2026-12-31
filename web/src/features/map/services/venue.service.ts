/** REST SERVICE CONSUMER LAYER - venues of Iași from OpenStreetMap (same sources as Archivium). */
import type { Category } from "@/shared/constants/categories";
import type { VenuePoint } from "../types/venue.types";
import { FALLBACK_VENUES } from "./venues.fallback";

const OVERPASS = ["https://overpass-api.de/api/interpreter", "https://overpass.kumi.systems/api/interpreter"];
const IASI_BOX = "47.11,27.50,47.22,27.69";
const QUERY = `[out:json][timeout:20];(
nwr["amenity"~"^(cinema|theatre|arts_centre|concert_hall|music_venue|events_venue|conference_centre)$"](${IASI_BOX});
nwr["tourism"~"^(museum|gallery)$"](${IASI_BOX});
nwr["leisure"~"^(stadium|sports_centre)$"](${IASI_BOX});
);out center tags;`;

interface OsmElement {
    type: string;
    id: number;
    lat?: number;
    lon?: number;
    center?: { lat: number; lon: number };
    tags?: Record<string, string>;
}

const categoryOf = (tags: Record<string, string>): Category => {
    if (tags.amenity === "cinema") return "FILM";
    if (tags.amenity === "theatre") return "THEATRE";
    if (tags.amenity === "concert_hall" || tags.amenity === "music_venue") return "MUSIC";
    if (tags.amenity === "conference_centre" || tags.amenity === "events_venue") return "CONFERENCE";
    if (tags.tourism) return "ART";
    if (tags.leisure) return "SPORT";
    return "OTHER";
};

const toVenue = (element: OsmElement): VenuePoint[] => {
    const tags = element.tags ?? {};
    const latitude = element.lat ?? element.center?.lat;
    const longitude = element.lon ?? element.center?.lon;
    if (!tags.name || latitude === undefined || longitude === undefined) return [];
    const address = [tags["addr:street"], tags["addr:housenumber"]].filter(Boolean).join(" ");
    return [{ id: `${element.type}-${element.id}`, name: tags.name, address, category: categoryOf(tags), latitude, longitude }];
};

export class VenueService {
    static async getVenues(): Promise<VenuePoint[]> {
        for (const url of OVERPASS) {
            try {
                const response = await fetch(url, { method: "POST", body: new URLSearchParams({ data: QUERY }), signal: AbortSignal.timeout(15_000) });
                if (!response.ok) continue;
                const venues = ((await response.json()) as { elements: OsmElement[] }).elements.flatMap(toVenue);
                if (venues.length) return venues;
            } catch {
                // try the next server
            }
        }
        return FALLBACK_VENUES;
    }

    /** Street and number at a point, for venues that OpenStreetMap lists without an address. */
    static async findStreet(latitude: number, longitude: number): Promise<string> {
        const params = new URLSearchParams({ lat: String(latitude), lon: String(longitude), format: "json", zoom: "18", addressdetails: "1" });
        const response = await fetch(`https://nominatim.openstreetmap.org/reverse?${params}`);
        if (!response.ok) throw new Error("lookup failed");
        const { address, display_name } = (await response.json()) as {
            address?: { road?: string; pedestrian?: string; square?: string; house_number?: string }; display_name?: string;
        };
        const street = address?.road ?? address?.pedestrian ?? address?.square;
        if (street) return [street, address?.house_number].filter(Boolean).join(" ");
        return display_name?.split(",").slice(0, 2).join(",") ?? "";
    }

    /** One address lookup, only when the user asks for it (Nominatim forbids search-as-you-type). */
    static async findAddress(text: string): Promise<VenuePoint | null> {
        const params = new URLSearchParams({ q: `${text}, Iași, România`, format: "json", limit: "1" });
        const response = await fetch(`https://nominatim.openstreetmap.org/search?${params}`);
        if (!response.ok) throw new Error("search failed");
        const [hit] = (await response.json()) as { place_id: number; display_name: string; lat: string; lon: string }[];
        return hit ? {
            id: `address-${hit.place_id}`, name: text, address: hit.display_name.split(",").slice(0, 3).join(","),
            category: "OTHER", latitude: Number(hit.lat), longitude: Number(hit.lon),
        } : null;
    }
}
