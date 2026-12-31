import { useEffect, useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { ImageIcon } from "lucide-react";
import { api } from "@/shared/services";
import { cn } from "@/shared/utils/cn";

/** Loaded through axios, so drafts stay private (the request carries the token). */
export const EventImage = ({ eventId, title, className }: { eventId: number; title: string; className?: string }) => {
    const { data } = useQuery({
        queryKey: ["event-image", eventId],
        queryFn: async () => (await api.get<Blob>(`/data/events/${eventId}/image`, { responseType: "blob" })).data,
        staleTime: 60_000,
    });
    const [url, setUrl] = useState("");

    useEffect(() => {
        if (!data?.size) return;
        const next = URL.createObjectURL(data);
        setUrl(next);
        return () => URL.revokeObjectURL(next);
    }, [data]);

    return url
        ? <img src={url} alt={`Poster: ${title}`} className={cn("rounded-lg object-cover", className)} />
        : <div className={cn("grid place-items-center rounded-lg bg-muted text-muted-foreground", className)}><ImageIcon aria-hidden /></div>;
};
