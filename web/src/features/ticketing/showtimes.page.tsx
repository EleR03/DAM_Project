/** UIX VIEW - programme: every title with its shows grouped by venue. */
import { useState } from "react";
import { Link } from "react-router-dom";
import { EventImage } from "@/shared/components/common/event-image";
import { Button } from "@/shared/components/ui/button";
import { CATEGORIES, inputClass } from "@/shared/constants/categories";
import { money } from "@/shared/utils/error-message";
import { Pager } from "./components/pager";
import { useLocations, useShowtimes } from "./hooks/useTicketing";
import type { Showtime } from "./types/ticketing.types";

const groupBy = (items: Showtime[], key: (item: Showtime) => string) =>
    items.reduce((groups, item) => groups.set(key(item), [...(groups.get(key(item)) ?? []), item]), new Map<string, Showtime[]>());


const NO_FILTERS = { text: "", city: "", venue: "", category: "", date: "", minPrice: "", maxPrice: "", page: 0 };

const ShowtimesPage = () => {
    const [filters, setFilters] = useState(NO_FILTERS);
    const { data, isPending, isError } = useShowtimes(filters);
    const locations = useLocations().data ?? [];
    const cities = [...new Set(locations.map((l) => l.city))];
    const venues = locations.filter((l) => !filters.city || l.city === filters.city).map((l) => l.venueName);
    const change = (values: Partial<typeof NO_FILTERS>) => setFilters({ ...filters, ...values, page: 0 });

    return (
        <section className="page-panel">
            <h1 className="page-title">Programme</h1>
            <div className="section-block space-y-3 p-4" role="search">
                <div className="grid gap-2 sm:grid-cols-2 lg:grid-cols-3">
                    <input aria-label="Search by title" data-testid="search-title" placeholder="Search by title" className={inputClass}
                        value={filters.text} onChange={(e) => change({ text: e.target.value })} />
                    <select aria-label="City" data-testid="filter-city" className={inputClass} value={filters.city} onChange={(e) => change({ city: e.target.value, venue: "" })}>
                        <option value="">All cities</option>
                        {cities.map((city) => <option key={city} value={city}>{city}</option>)}
                    </select>
                    <select aria-label="Venue" className={inputClass} value={filters.venue} onChange={(e) => change({ venue: e.target.value })}>
                        <option value="">All venues</option>
                        {venues.map((venue) => <option key={venue} value={venue}>{venue}</option>)}
                    </select>
                    <input aria-label="Minimum price" type="number" min="0" placeholder="Price from (RON)" className={inputClass}
                        value={filters.minPrice} onChange={(e) => change({ minPrice: e.target.value })} />
                    <input aria-label="Maximum price" type="number" min="0" placeholder="Price up to (RON)" className={inputClass}
                        value={filters.maxPrice} onChange={(e) => change({ maxPrice: e.target.value })} />
                    <input aria-label="Date" type="date" className={inputClass} value={filters.date} onChange={(e) => change({ date: e.target.value })} />
                </div>
                <div className="flex flex-wrap gap-2" role="group" aria-label="Category">
                    {[["", "All"], ...Object.entries(CATEGORIES)].map(([value, label]) => (
                        <Button key={value} size="sm" variant={filters.category === value ? "default" : "outline"} aria-pressed={filters.category === value}
                            onClick={() => change({ category: value })}>{label}</Button>
                    ))}
                    <Button size="sm" variant="ghost" onClick={() => setFilters(NO_FILTERS)}>Reset filters</Button>
                </div>
            </div>
            {isPending ? <p className="empty-state">Loading...</p>
                : isError ? <p role="alert" className="empty-state">The programme could not be loaded.</p>
                    : data.items.length === 0 ? <p className="empty-state">No shows found.</p>
                        : [...groupBy(data.items, (s) => s.title)].map(([title, shows]) => (
                            <article key={title} className="space-y-3">
                                <div className="flex items-center gap-3">
                                    <EventImage eventId={shows[0].eventId} title={title} className="h-24 w-16" />
                                    <div>
                                        <h2 className="text-lg font-semibold">{title}</h2>
                                        <p className="page-subtitle">{CATEGORIES[shows[0].category ?? "OTHER"]}</p>
                                    </div>
                                </div>
                                {[...groupBy(shows, (s) => `${s.venueName} · ${s.city}`)].map(([venue, venueShows]) => (
                                    <div key={venue} className="section-block p-4">
                                        <h3 className="mb-3 text-sm font-semibold uppercase tracking-wide text-brand">{venue}</h3>
                                        <div className="grid grid-cols-2 gap-3 md:grid-cols-4">
                                            {venueShows.map((show) => (
                                                <Link key={show.eventId} to={`/events/${show.eventId}`} data-testid="showtime"
                                                    className="rounded-lg border p-3 text-center transition hover:border-brand hover:bg-brand/10">
                                                    <span className="block text-lg font-semibold">
                                                        {new Date(show.startAt).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })}
                                                    </span>
                                                    <span className="block text-sm">{show.hallName}</span>
                                                    <span className="block text-xs text-muted-foreground">
                                                        {new Date(show.startAt).toLocaleDateString()} · {show.availableSeats} free · from {money(show.basePrice, show.currency)}
                                                    </span>
                                                </Link>
                                            ))}
                                        </div>
                                    </div>
                                ))}
                            </article>
                        ))}
            {data && <Pager page={data.page} totalPages={data.totalPages} onChange={(page) => setFilters({ ...filters, page })} />}
        </section>
    );
};

export const Component = ShowtimesPage;
