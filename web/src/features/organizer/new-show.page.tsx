/** UIX VIEW - a new show is saved as a draft and published from the drafts page. */
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuthStatus } from "@/features/auth/hooks";
import { Button } from "@/shared/components/ui/button";
import { ROUTES } from "@/shared/constants";
import { inputClass } from "@/shared/constants/categories";
import { ContentFields } from "./components/content-fields";
import { useOrganizer } from "./hooks/useOrganizer";
import type { NewShow } from "./types/organizer.types";

const NewShowPage = () => {
    const { user } = useAuthStatus();
    const navigate = useNavigate();
    const { halls, createShow } = useOrganizer(user!.id);
    const [show, setShow] = useState<NewShow>({ hallId: "", title: "", startAt: "", minutes: "120", basePrice: "30", category: "FILM", about: "", image: null });

    const field = (name: "title" | "startAt" | "minutes" | "basePrice", label: string, type = "text") => (
        <label className="space-y-1 text-sm">
            <span>{label}</span>
            <input name={name} type={type} required min={type === "number" ? 0 : undefined} className={inputClass} value={show[name]}
                onChange={(e) => setShow({ ...show, [name]: e.target.value })} />
        </label>
    );

    return (
        <section className="page-panel">
            <h1 className="page-title">Add show</h1>
            <form data-testid="show-form" className="section-block grid gap-3 p-4 md:grid-cols-2"
                onSubmit={(e) => { e.preventDefault(); createShow.mutate(show, { onSuccess: () => navigate(ROUTES.DRAFTS) }); }}>
                <label className="space-y-1 text-sm">
                    <span>Hall (<Link className="text-brand underline" to={ROUTES.HALLS}>add a hall</Link>)</span>
                    <select name="hallId" required className={inputClass} value={show.hallId} onChange={(e) => setShow({ ...show, hallId: e.target.value })}>
                        <option value="">Choose a hall</option>
                        {halls.data?.map((h) => <option key={h.hallId} value={h.hallId}>{h.venueName} · {h.name} ({h.capacity})</option>)}
                    </select>
                </label>
                {field("title", "Title")}
                {field("startAt", "Starts at", "datetime-local")}
                {field("minutes", "Duration (minutes)", "number")}
                {field("basePrice", "Base price (RON)", "number")}
                <ContentFields value={show} onChange={(content) => setShow({ ...show, ...content })} />
                <Button type="submit" className="self-end" disabled={createShow.isPending}>Save draft</Button>
            </form>
        </section>
    );
};

export const Component = NewShowPage;
