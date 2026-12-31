import { useEffect, useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { Avatar } from "@/shared/components/ui/avatar";
import { api } from "@/shared/services";
import { cn } from "@/shared/utils/cn";

/** The signed-in person's picture, or the initials. */
export const UserAvatar = ({ userId, name, className }: { userId: number; name: string; className?: string }) => {
    const { data } = useQuery({
        queryKey: ["avatar", userId],
        queryFn: async () => (await api.get<Blob>("/me/avatar", { responseType: "blob" })).data,
        staleTime: 60_000,
    });
    const [url, setUrl] = useState<string>();

    useEffect(() => {
        if (!data?.size) { setUrl(undefined); return; }
        const next = URL.createObjectURL(data);
        setUrl(next);
        return () => URL.revokeObjectURL(next);
    }, [data]);

    return (
        <Avatar className={cn("size-8", className)}>
            {url && <Avatar.Image src={url} alt="Profile picture" className="object-cover" />}
            <Avatar.Fallback>{name.split(" ").map((part) => part[0]).join("").slice(0, 2).toUpperCase()}</Avatar.Fallback>
        </Avatar>
    );
};
