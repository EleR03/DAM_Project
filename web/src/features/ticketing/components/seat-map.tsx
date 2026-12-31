/** UIX VIEW - the hall as in a cinema: screen on top, rows, aisles, seat categories. */
import { cn } from "@/shared/utils/cn";
import { money } from "@/shared/utils/error-message";
import type { SeatDto, SeatMapDto } from "../types/ticketing.types";

const seatStyle = (seat: SeatDto, selected: boolean) => {
    if (selected) return "border-brand bg-brand text-white";
    if (seat.status !== "AVAILABLE") return "cursor-not-allowed border-transparent bg-muted text-muted-foreground/50";
    if (seat.type === "VIP") return "border-amber-500 bg-amber-500/15 hover:bg-amber-500/40";
    if (seat.type === "ACCESSIBLE") return "border-sky-500 bg-sky-500/15 hover:bg-sky-500/40";
    return "border-border bg-card hover:bg-brand/20";
};

const LEGEND = [
    ["Standard", "border-border bg-card"],
    ["VIP", "border-amber-500 bg-amber-500/15"],
    ["Accessible", "border-sky-500 bg-sky-500/15"],
    ["Selected", "border-brand bg-brand"],
    ["Taken", "border-transparent bg-muted"],
];

export const SeatMap = ({ map, selected, onToggle }: { map: SeatMapDto; selected: number[]; onToggle: (seat: SeatDto) => void }) => {
    const rows = [...new Set(map.seats.map((seat) => seat.row))];

    return (
        <div className="section-block space-y-4 p-4">
            <div className="overflow-x-auto pb-2">
                <div className="mx-auto w-max space-y-1.5">
                    <div className="mb-6 h-6 rounded-t-[50%] border-t-4 border-brand text-center text-xs text-muted-foreground">SCREEN</div>
                    {rows.map((row) => (
                        <div key={row} className="flex items-center gap-1.5">
                            <span className="w-5 text-xs text-muted-foreground">{row}</span>
                            {map.seats.filter((seat) => seat.row === row).sort((a, b) => a.number - b.number).map((seat) => {
                                const isSelected = selected.includes(seat.eventSeatId);
                                const free = seat.status === "AVAILABLE";
                                return (
                                    <button
                                        key={seat.eventSeatId}
                                        type="button"
                                        data-testid={`seat-${seat.label}`}
                                        disabled={!free && !isSelected}
                                        aria-pressed={isSelected}
                                        aria-label={`Seat ${seat.label}, ${seat.type.toLowerCase()}, ${money(seat.price, map.currency)}, ${free ? "available" : "taken"}`}
                                        onClick={() => onToggle(seat)}
                                        className={cn(
                                            "size-7 rounded-t-lg border text-[11px] transition focus-visible:ring-2 focus-visible:ring-ring focus-visible:outline-none",
                                            map.aisles.includes(seat.number) && "mr-5",
                                            seatStyle(seat, isSelected),
                                        )}
                                    >
                                        {seat.number}
                                    </button>
                                );
                            })}
                        </div>
                    ))}
                </div>
            </div>
            <ul className="flex flex-wrap justify-center gap-4 text-xs">
                {LEGEND.map(([label, style]) => (
                    <li key={label} className="flex items-center gap-1.5"><span className={cn("size-3.5 rounded-sm border", style)} />{label}</li>
                ))}
            </ul>
        </div>
    );
};
