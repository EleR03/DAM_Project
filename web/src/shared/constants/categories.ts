/** The predefined categories (same values as the backend enum EventCategory). */
export const CATEGORIES = {
    FILM: "Film",
    MUSIC: "Music",
    THEATRE: "Theatre",
    SPORT: "Sport",
    ART: "Art",
    FESTIVAL: "Festival",
    CONFERENCE: "Conference",
    EDUCATION: "Education",
    OTHER: "Other",
} as const;

export type Category = keyof typeof CATEGORIES;

export const inputClass = "h-10 w-full rounded-md border bg-card px-3 text-sm";

export const CATEGORY_COLORS: Record<Category, string> = {
    FILM: "#dc2626",
    MUSIC: "#9333ea",
    THEATRE: "#ea580c",
    SPORT: "#16a34a",
    ART: "#2563eb",
    FESTIVAL: "#db2777",
    CONFERENCE: "#0891b2",
    EDUCATION: "#ca8a04",
    OTHER: "#64748b",
};
