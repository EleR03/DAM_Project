import { Subscriptions } from "./components/subscriptions-tab";
import { Search } from "lucide-react";
/** UIX VIEW - administration, one tab per task. */
import { useState } from "react";
import { StatCard } from "@/shared/components/common/stat-card";
import { Button } from "@/shared/components/ui/button";
import { Dialog } from "@/shared/components/ui/dialog";
import { inputClass } from "@/shared/constants/categories";
import { useAdminAction, useAdminData } from "./hooks/useAdmin";
import { AdminService } from "./services/admin.service";
import type { AdminHallDto, AdminUserDto } from "./types/admin.types";

const LABELS: Record<string, string> = {
    participants: "Participants", organizers: "Organizers", pendingRequests: "Pending requests", activeUsers: "Active users", suspendedUsers: "Suspended users",
    publishedEvents: "Published events", events: "All events", ticketsSold: "Tickets sold", revenue: "Ticket revenue (RON)",
};

const Dashboard = () => {
    const { data = {} } = useAdminData(["dashboard"], () => AdminService.getDashboard());
    return (
        <div className="grid grid-cols-2 gap-3 md:grid-cols-4">
            {Object.entries(data).map(([key, value]) => <StatCard key={key} label={LABELS[key] ?? key} value={value} />)}
        </div>
    );
};

const Requests = () => {
    const pending = useAdminData(["organizers"], () => AdminService.getPendingOrganizers());
    const applications = useAdminData(["applications"], () => AdminService.getApplications());
    const action = useAdminAction();
    const [reason, setReason] = useState("");

    return (
        <>
            <h2 className="font-semibold">New organizer accounts</h2>
            {!pending.data?.length && <p className="page-subtitle">No pending accounts.</p>}
            {pending.data?.map((o) => (
                <article key={o.id} className="section-block flex items-center justify-between gap-3 p-4">
                    <span>{o.firstName} {o.lastName} · {o.email}</span>
                    <Button data-testid={`approve-${o.email}`} disabled={action.isPending} onClick={() => action.mutate(() => AdminService.approveOrganizer(o.id))}>Approve</Button>
                </article>
            ))}
            <h2 className="font-semibold">Company requests</h2>
            {!applications.data?.length && <p className="page-subtitle">No pending requests.</p>}
            {applications.data?.map((a) => (
                <article key={a.applicationId} className="section-block space-y-2 p-4">
                    <p className="font-semibold">{a.legalName} · {a.email}</p>
                    <p className="page-subtitle">Reg. {a.registrationNumber} · Tax {a.taxNumber} · {a.address}, {a.city} · {a.phone} {a.website}</p>
                    <div className="flex flex-wrap gap-2">
                        <Button variant="outline" onClick={() => action.mutate(() => AdminService.downloadDocument(a.applicationId, a.documentName))}>Download document</Button>
                        <Button data-testid={`approve-request-${a.email}`} disabled={action.isPending} onClick={() => action.mutate(() => AdminService.approveApplication(a.applicationId))}>Approve</Button>
                        <input aria-label="Rejection reason" placeholder="Rejection reason" className={`${inputClass} max-w-xs`} value={reason} onChange={(e) => setReason(e.target.value)} />
                        <Button variant="destructive" disabled={!reason.trim() || action.isPending} onClick={() => action.mutate(() => AdminService.rejectApplication(a.applicationId, reason))}>Reject</Button>
                    </div>
                </article>
            ))}
        </>
    );
};

/** Confirmation window; with askReason the text is required before confirming. */
const ConfirmDialog = ({ title, text, confirm, askReason, onConfirm, onClose }: {
    title: string; text: string; confirm: string; askReason?: boolean; onConfirm: (reason: string) => void; onClose: () => void;
}) => {
    const [reason, setReason] = useState("");
    return (
        <Dialog open onOpenChange={(open) => { if (!open) onClose(); }}>
            <Dialog.Content>
                <Dialog.Title>{title}</Dialog.Title>
                <Dialog.Description>{text}</Dialog.Description>
                {askReason && (
                    <textarea aria-label="Reason" placeholder="Reason (the person will see it at login)" maxLength={300} rows={3}
                        className="w-full rounded-md border bg-card p-3 text-sm" value={reason} onChange={(e) => setReason(e.target.value)} />
                )}
                <div className="flex justify-end gap-2">
                    <Button variant="outline" onClick={onClose}>Cancel</Button>
                    <Button variant="destructive" data-testid="confirm" disabled={askReason && !reason.trim()} onClick={() => { onConfirm(reason.trim()); onClose(); }}>{confirm}</Button>
                </div>
            </Dialog.Content>
        </Dialog>
    );
};

const ROLE_TABS = [["", "All"], ["PARTICIPANT", "Participants"], ["ORGANIZER", "Organizers"], ["ADMINISTRATOR", "Administrators"]];

const STATUS_STYLE: Record<string, string> = {
    ACTIVE: "bg-emerald-500/15 text-emerald-700", SUSPENDED: "bg-destructive/15 text-destructive", PENDING: "bg-amber-500/15 text-amber-700",
};

const Users = () => {
    const [text, setText] = useState("");
    const [role, setRole] = useState("");
    const [status, setStatusFilter] = useState("");
    const [target, setTarget] = useState<AdminUserDto | null>(null);
    const users = useAdminData(["users", text, role, status], () => AdminService.getUsers(text, role, status));
    const action = useAdminAction();

    return (
        <>
            <label className="relative block shrink-0">
                <Search aria-hidden className="absolute left-4 top-1/2 size-5 -translate-y-1/2 text-muted-foreground" />
                <input aria-label="Search users" placeholder="Search by name or email" className="h-14 w-full rounded-xl border bg-card pl-12 pr-4 text-base" value={text} onChange={(e) => setText(e.target.value)} />
            </label>
            <div className="flex flex-wrap items-center justify-between gap-3">
                <div className="flex flex-wrap gap-2" role="group" aria-label="Role">
                    {ROLE_TABS.map(([value, label]) => (
                        <Button key={label} size="sm" data-testid={`role-${label}`} aria-pressed={role === value} variant={role === value ? "default" : "outline"} onClick={() => setRole(value)}>{label}</Button>
                    ))}
                </div>
                <select aria-label="Status" className="h-9 rounded-md border bg-card px-3 text-sm" value={status} onChange={(e) => setStatusFilter(e.target.value)}>
                    <option value="">All statuses</option>
                    <option value="ACTIVE">Active</option>
                    <option value="SUSPENDED">Suspended</option>
                    <option value="PENDING">Pending</option>
                </select>
            </div>
            <div className="section-block overflow-x-auto">
                <table className="w-full text-left text-sm">
                    <thead className="bg-muted/50"><tr><th className="p-3">Name</th><th className="p-3">Email</th><th className="p-3">Role</th><th className="p-3">Status</th><th className="p-3 text-right">Action</th></tr></thead>
                    <tbody>
                        {users.data?.map((u) => (
                            <tr key={u.id} className="border-t">
                                <td className="p-3 font-medium">{u.firstName} {u.lastName}</td>
                                <td className="p-3">{u.email}</td>
                                <td className="p-3 capitalize">{u.role.toLowerCase()}</td>
                                <td className="p-3">
                                    <span className={`rounded-full px-2 py-0.5 text-xs font-medium ${STATUS_STYLE[u.status] ?? "bg-muted"}`}>{u.status.toLowerCase()}</span>
                                    {u.suspensionReason && <span className="block text-xs text-destructive">Reason: {u.suspensionReason}</span>}
                                </td>
                                <td className="p-3 text-right">
                                    {u.role !== "ADMINISTRATOR" && u.status !== "DELETED" && (
                                        <Button variant="outline" size="sm" data-testid={`status-${u.email}`} disabled={action.isPending}
                                            onClick={() => u.status === "SUSPENDED" ? action.mutate(() => AdminService.setStatus(u.id, "ACTIVE")) : setTarget(u)}>
                                            {u.status === "SUSPENDED" ? "Reactivate" : "Suspend"}
                                        </Button>
                                    )}
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
                {users.data?.length === 0 && <p className="p-4 text-sm text-muted-foreground">No users match.</p>}
            </div>
            <p className="page-subtitle">{users.data?.length ?? 0} shown (at most 200).</p>
            {target && (
                <ConfirmDialog title={`Suspend ${target.firstName} ${target.lastName}`} text={`${target.email} will be signed out and cannot log in.`}
                    confirm="Suspend" askReason onClose={() => setTarget(null)}
                    onConfirm={(reason) => action.mutate(() => AdminService.setStatus(target.id, "SUSPENDED", reason))} />
            )}
        </>
    );
};

const Halls = () => {
    const [target, setTarget] = useState<AdminHallDto | null>(null);
    const halls = useAdminData(["halls"], () => AdminService.getHalls());
    const action = useAdminAction();

    return (
        <>
            {!halls.data?.length && <p className="page-subtitle">No halls.</p>}
            {halls.data?.map((h) => (
                <article key={h.hallId} className="section-block flex flex-wrap items-center justify-between gap-3 p-4 text-sm">
                    <span>{h.venueName}, {h.city} · {h.name} · {h.capacity} seats</span>
                    <Button variant="destructive" size="sm" data-testid={`delete-hall-${h.hallId}`} disabled={action.isPending} onClick={() => setTarget(h)}>Delete</Button>
                </article>
            ))}
            {target && (
                <ConfirmDialog title={`Delete ${target.name}`} text="The hall can no longer be used for new shows. Past events and tickets are kept."
                    confirm="Delete" onClose={() => setTarget(null)} onConfirm={() => action.mutate(() => AdminService.deleteHall(target.hallId))} />
            )}
        </>
    );
};

const Events = () => {
    const events = useAdminData(["events"], () => AdminService.getEvents());
    const action = useAdminAction();

    return events.data?.map((e) => (
        <article key={e.eventId} className="section-block flex flex-wrap items-center justify-between gap-3 p-4 text-sm">
            <span>{e.title} · {new Date(e.startAt).toLocaleString()} · {e.status}</span>
            {e.status === "PUBLISHED" && <Button variant="destructive" size="sm" disabled={action.isPending} onClick={() => action.mutate(() => AdminService.cancelEvent(e.eventId))}>Cancel event</Button>}
        </article>
    ));
};

const Audit = () => {
    const audit = useAdminData(["audit"], () => AdminService.getAudit());
    const roles = useAdminData(["roles"], () => AdminService.getRoleMatrix());

    return (
        <>
            <h2 className="font-semibold">Administrative actions</h2>
            {!audit.data?.length && <p className="page-subtitle">Nothing recorded yet.</p>}
            {audit.data?.map((a) => <p key={a.auditId} className="text-sm">{new Date(a.createdAt).toLocaleString()} · admin {a.actorId} · {a.action} · {a.details}</p>)}
            <h2 className="font-semibold">Roles and permissions</h2>
            {Object.entries(roles.data ?? {}).map(([role, permissions]) => (
                <article key={role} className="section-block p-4">
                    <h3 className="font-semibold">{role}</h3>
                    <p className="page-subtitle break-words">{permissions.join(", ")}</p>
                </article>
            ))}
        </>
    );
};

const TABS = { Dashboard, Requests, Users, Subscriptions, Events, Halls, Audit };

const AdminPage = () => {
    const [tab, setTab] = useState<keyof typeof TABS>("Requests");
    const Tab = TABS[tab];

    return (
        <section className="page-panel">
            <h1 className="page-title">Administration</h1>
            <div className="flex flex-wrap gap-2" role="tablist">
                {(Object.keys(TABS) as (keyof typeof TABS)[]).map((name) => (
                    <Button key={name} role="tab" aria-selected={tab === name} variant={tab === name ? "default" : "outline"} onClick={() => setTab(name)}>{name}</Button>
                ))}
            </div>
            <Tab />
        </section>
    );
};

export const Component = AdminPage;
