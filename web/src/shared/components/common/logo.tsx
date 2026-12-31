import { cn } from "@/shared/utils/cn";

/** Original mark of Elide Events: a serif "E" framed by a ticket. */
export const LogoMark = ({ className }: { className?: string }) => (
    <svg viewBox="0 0 48 48" aria-hidden className={cn("size-9 text-brand", className)}>
        <path fill="currentColor" d="M6 9h36a3 3 0 0 1 3 3v7a5 5 0 0 0 0 10v7a3 3 0 0 1-3 3H6a3 3 0 0 1-3-3v-7a5 5 0 0 0 0-10v-7a3 3 0 0 1 3-3Z" />
        <text x="24" y="33" textAnchor="middle" fontSize="27" fontFamily="Cinzel, Georgia, serif" fill="#f6ead7">E</text>
    </svg>
);

export const Logo = ({ stacked = false }: { stacked?: boolean }) => (
    <span className={cn("inline-flex items-center gap-2", stacked && "flex-col gap-3 text-center")}>
        <LogoMark className={stacked ? "size-16" : undefined} />
        <span className="leading-tight">
            <span className={cn("block font-semibold uppercase tracking-[0.18em]", stacked ? "text-3xl" : "text-sm")} style={{ fontFamily: "Cinzel, Georgia, serif" }}>Elide Events</span>
            <span className={cn("block uppercase tracking-[0.3em] text-muted-foreground", stacked ? "text-xs" : "hidden text-[8px] sm:block")}>Shows · Tickets · Venues</span>
        </span>
    </span>
);
