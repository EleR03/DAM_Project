/** UIX VIEW - event cards of the organizer with the actions allowed in their state. */
import { useState } from "react";
import { Link } from "react-router-dom";
import { useAuthStatus } from "@/features/auth/hooks";
import { EventImage } from "@/shared/components/common/event-image";
import { Button } from "@/shared/components/ui/button";
import { CATEGORIES, type Category } from "@/shared/constants/categories";
import { useOrganizer } from "../hooks/useOrganizer";
import type { MyShowDto } from "../types/organizer.types";
import { ContentFields, type Content } from "./content-fields";

const EditShow = ({ show, pending, onSave }: { show: MyShowDto; pending: boolean; onSave: (content: Content) => void }) => {
    const [content, setContent] = useState<Content>({ category: show.category, about: show.about ?? "", image: null });
    return (
        <form className="grid gap-3 p-4 md:grid-cols-2" onSubmit={(e) => { e.preventDefault(); onSave(content); }}>
            <ContentFields value={content} onChange={setContent} />
            <Button type="submit" disabled={pending}>Save</Button>
        </form>
    );
};

export const ShowList = ({ title, statuses, empty }: { title: string; statuses: string[]; empty: string }) => {
    const { user } = useAuthStatus();
    const { shows, publish, cancel, removeDraft, saveContent } = useOrganizer(user!.id);
    const [editing, setEditing] = useState<number | null>(null);
    const list = shows.data?.filter((s) => statuses.includes(s.status)) ?? [];

    return (
        <div className="space-y-3">
            <h2 className="text-lg font-semibold">{title} ({list.length})</h2>
            {list.length === 0 && <p className="empty-state">{empty}</p>}
            <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
                {list.map((item) => (
                    <article key={item.eventId} data-testid="my-show" className={`section-block overflow-hidden ${editing === item.eventId ? "sm:col-span-2 xl:col-span-3" : ""}`}>
                        <EventImage eventId={item.eventId} title={item.title} className="h-40 w-full rounded-none" />
                        <div className="space-y-2 p-4">
                            <p className="text-xs font-medium uppercase tracking-wide text-brand">{CATEGORIES[item.category as Category] ?? "Other"} · {item.status}</p>
                            <h3 className="font-semibold">{item.title}</h3>
                            <p className="page-subtitle">{new Date(item.startAt).toLocaleString()}</p>
                            <div className="flex flex-wrap gap-2">
                                {item.status === "DRAFT" && <Button size="sm" disabled={publish.isPending || user?.status !== "ACTIVE"} onClick={() => publish.mutate(item.eventId)}>Publish</Button>}
                                {(item.status === "DRAFT" || item.status === "PUBLISHED") && <Button size="sm" variant="outline" onClick={() => setEditing(editing === item.eventId ? null : item.eventId)}>Edit</Button>}
                                <Button size="sm" variant="outline" asChild><Link to={`/organizer/events/${item.eventId}`}>Report</Link></Button>
                                {item.status === "DRAFT" && <Button size="sm" variant="destructive" disabled={removeDraft.isPending} onClick={() => removeDraft.mutate(item.eventId)}>Delete</Button>}
                                {item.status === "PUBLISHED" && <Button size="sm" variant="destructive" disabled={cancel.isPending} onClick={() => cancel.mutate(item.eventId)}>Cancel show</Button>}
                            </div>
                        </div>
                        {editing === item.eventId && (
                            <EditShow show={item} pending={saveContent.isPending}
                                onSave={(content) => saveContent.mutate({ eventId: item.eventId, ...content }, { onSuccess: () => setEditing(null) })} />
                        )}
                    </article>
                ))}
            </div>
        </div>
    );
};
