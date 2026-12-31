import { AdminStats, OrganizerStats } from "./components/role-stats";
/** UIX VIEW - profile in the Archivium layout: identity, activity numbers, account rows. */
import { useState, type ReactNode } from "react";
import { useQueryClient } from "@tanstack/react-query";
import { Link } from "react-router-dom";
import { Bell, Briefcase, ChevronRight, Heart, History, Lock, Receipt, Settings2, SunMoon, Trash2 } from "lucide-react";
import { useAuthActions, useAuthStatus } from "@/features/auth/hooks";
import { useAuthStore } from "@/features/auth/store";
import { useSubscriptions } from "@/features/notifications/hooks/useNotifications";
import { FileButton } from "@/shared/components/common/file-button";
import { UserAvatar } from "@/shared/components/common/user-avatar";
import { StatCard } from "@/shared/components/common/stat-card";
import { useTheme } from "@/shared/components/theme/theme-provider";
import { Button } from "@/shared/components/ui/button";
import { CATEGORIES, inputClass } from "@/shared/constants/categories";
import { money } from "@/shared/utils/error-message";
import { useActivity, useProfileAction } from "./hooks/useProfile";
import { ProfileService } from "./services/profile.service";
import type { EventCardDto } from "./types/profile.types";

const AccountRow = ({ icon, label, children }: { icon: ReactNode; label: string; children: ReactNode }) => {
    const [open, setOpen] = useState(false);
    return (
        <div className="border-b border-border/70">
            <button type="button" aria-expanded={open} onClick={() => setOpen(!open)} className="flex w-full items-center gap-3 py-4 text-left [&_svg]:size-4">
                <span className="text-brand">{icon}</span>
                <span className="flex-1 text-sm font-medium">{label}</span>
                <ChevronRight className={open ? "rotate-90 transition" : "transition"} />
            </button>
            {open && <div className="space-y-3 pb-4">{children}</div>}
        </div>
    );
};

const EventList = ({ events, empty }: { events: EventCardDto[]; empty: string }) =>
    events.length === 0 ? <p className="page-subtitle">{empty}</p> : (
        <ul className="space-y-2 text-sm">
            {events.map((event) => (
                <li key={event.eventId}>
                    <Link to={`/events/${event.eventId}`} className="font-medium hover:underline">{event.title}</Link>
                    <span className="text-muted-foreground"> · {CATEGORIES[event.category ?? "OTHER"]} · {new Date(event.startAt).toLocaleDateString()}
                        {event.viewCount > 0 && ` · viewed ${event.viewCount}×`}</span>
                </li>
            ))}
        </ul>
    );

const ProfilePage = () => {
    const { user } = useAuthStatus();
    const isBuyer = user!.role === "PARTICIPANT";
    const setUser = useAuthStore((state) => state.setUser);
    const { logout } = useAuthActions();
    const { theme, setTheme } = useTheme();
    const queryClient = useQueryClient();
    const { history, favorites, orders, requests } = useActivity(isBuyer);
    const [profile, setProfile] = useState({ firstName: user!.firstName, lastName: user!.lastName, phone: user!.phone ?? "" });
    const [passwords, setPasswords] = useState({ currentPassword: "", newPassword: "" });
    const [deletePassword, setDeletePassword] = useState("");

    const save = useProfileAction(ProfileService.update.bind(ProfileService), "Profile saved.", () => setUser({ ...user!, ...profile }));
    const password = useProfileAction(ProfileService.changePassword.bind(ProfileService), "Password changed. Please log in again.", () => logout());
    const remove = useProfileAction(ProfileService.deleteAccount.bind(ProfileService), "Account deleted.", () => logout());
    const apply = useProfileAction(ProfileService.apply.bind(ProfileService), "Request sent to the administrator.",
        () => queryClient.invalidateQueries({ queryKey: ["my-requests"] }));

    const refreshPicture = () => queryClient.invalidateQueries({ queryKey: ["avatar"] });
    const picture = useProfileAction(ProfileService.uploadPicture.bind(ProfileService), "Photo saved.", refreshPicture);
    const removePicture = useProfileAction(ProfileService.removePicture.bind(ProfileService), "Photo removed.", refreshPicture);
    const { current: followed, save: follow } = useSubscriptions(isBuyer);

    const visited = history.data ?? [];
    const perCategory = Object.entries(CATEGORIES)
        .map(([key, label]) => ({ label, count: visited.filter((e) => (e.category ?? "OTHER") === key).length }))
        .filter((c) => c.count > 0);
    const latest = requests.data?.[0];
    const mayApply = user!.role !== "ADMINISTRATOR" && (!latest || latest.status === "REJECTED");

    return (
        <section className="page-panel mx-auto w-full max-w-3xl">
            <div className="flex items-center gap-4">
                <UserAvatar userId={user!.id} name={`${user!.firstName} ${user!.lastName}`} className="size-20 text-2xl" />
                <div>
                    <h1 className="page-title">{user!.firstName} {user!.lastName}</h1>
                    <p className="page-subtitle">{user!.email} · {user!.role.toLowerCase()} · {user!.status.toLowerCase()}</p>
                </div>
            </div>

            <div className="flex flex-wrap items-center gap-3">
                <FileButton label="Choose photo" name="avatar" accept="image/jpeg,image/png,image/webp"
                    onFile={(file) => { if (file) picture.mutate(file); }} />
                <Button variant="ghost" size="sm" disabled={removePicture.isPending} onClick={() => removePicture.mutate(undefined)}>Remove photo</Button>
            </div>

            {user!.role === "ORGANIZER" && <OrganizerStats />}
            {user!.role === "ADMINISTRATOR" && <AdminStats />}
            {isBuyer && (
                <>
            <div className="grid grid-cols-3 gap-3">
                <StatCard label="Events visited" value={visited.length} />
                <StatCard label="Categories" value={perCategory.length} />
                <StatCard label="Favorites" value={favorites.data?.length ?? 0} />
            </div>
            {perCategory.length > 0 && (
                <div className="section-block space-y-2 p-4">
                    <h2 className="font-semibold">Visited by category</h2>
                    {perCategory.map((c) => (
                        <div key={c.label} className="flex items-center gap-2 text-sm">
                            <span className="w-28">{c.label}</span>
                            <span className="h-2 rounded-full bg-brand" style={{ width: `${(c.count / visited.length) * 60}%` }} />
                            <span>{c.count}</span>
                        </div>
                    ))}
                </div>
            )}
                </>
            )}

            <div>
                {isBuyer && (
                    <>
                <h2 className="section-kicker text-brand">Activity</h2>
                <AccountRow icon={<History />} label="History of visited events"><EventList events={visited} empty="You have not opened any event yet." /></AccountRow>
                <AccountRow icon={<Heart />} label="Favorites"><EventList events={favorites.data ?? []} empty="No favorites yet." /></AccountRow>
                <AccountRow icon={<Receipt />} label="Order history">
                    {orders.data?.length ? orders.data.map((o) => (
                        <p key={o.orderId} className="text-sm">#{o.orderId} · {o.title} · {money(o.total, o.currency)} · {o.status}
                            {o.status === "PENDING" && <Link className="ml-2 text-brand underline" to={`/checkout/${o.orderId}`}>Resume reservation</Link>}</p>
                    )) : <p className="page-subtitle">No orders yet.</p>}
                </AccountRow>
                    </>
                )}

                <h2 className="section-kicker mt-4 text-brand">Settings</h2>
                <AccountRow icon={<Settings2 />} label="Profile settings">
                    <form className="space-y-2" onSubmit={(e) => { e.preventDefault(); save.mutate(profile); }}>
                        <input aria-label="First name" required className={inputClass} value={profile.firstName} onChange={(e) => setProfile({ ...profile, firstName: e.target.value })} />
                        <input aria-label="Last name" required className={inputClass} value={profile.lastName} onChange={(e) => setProfile({ ...profile, lastName: e.target.value })} />
                        <input aria-label="Phone" placeholder="Phone" className={inputClass} value={profile.phone} onChange={(e) => setProfile({ ...profile, phone: e.target.value })} />
                        <Button type="submit" disabled={save.isPending}>Save changes</Button>
                    </form>
                </AccountRow>
                <AccountRow icon={<Lock />} label="Security: change password">
                    <form className="space-y-2" onSubmit={(e) => { e.preventDefault(); password.mutate(passwords); }}>
                        <input aria-label="Current password" type="password" required placeholder="Current password" className={inputClass} value={passwords.currentPassword} onChange={(e) => setPasswords({ ...passwords, currentPassword: e.target.value })} />
                        <input aria-label="New password" type="password" required placeholder="New password" className={inputClass} value={passwords.newPassword} onChange={(e) => setPasswords({ ...passwords, newPassword: e.target.value })} />
                        <Button type="submit" disabled={password.isPending}>Change password</Button>
                    </form>
                </AccountRow>
                {isBuyer && (
                <AccountRow icon={<Bell />} label="Notifications">
                    <p className="page-subtitle">You are notified when an event of a chosen category is published.</p>
                    <div className="flex flex-wrap gap-2" role="group" aria-label="Notification categories">
                        {Object.entries(CATEGORIES).map(([key, label]) => {
                            const on = followed.data?.includes(key) ?? false;
                            return (
                                <Button key={key} size="sm" data-testid={`follow-${key}`} aria-pressed={on} variant={on ? "default" : "outline"} disabled={follow.isPending || !followed.data}
                                    onClick={() => follow.mutate(on ? followed.data!.filter((c) => c !== key) : [...followed.data!, key])}>{label}</Button>
                            );
                        })}
                    </div>
                </AccountRow>
                )}
                <AccountRow icon={<SunMoon />} label="Appearance">
                    <div className="flex gap-2">
                        {(["light", "dark", "system"] as const).map((t) => (
                            <Button key={t} size="sm" variant={theme === t ? "default" : "outline"} onClick={() => setTheme(t)}>{t}</Button>
                        ))}
                    </div>
                </AccountRow>

                {user!.role !== "ADMINISTRATOR" && (
                    <AccountRow icon={<Briefcase />} label={user!.role === "ORGANIZER" ? "Company verification" : "Become an organizer"}>
                        {latest && (
                            <p className="text-sm">{latest.legalName}: <strong>{latest.status}</strong>
                                {latest.rejectionReason && ` — ${latest.rejectionReason}`}
                                {latest.status === "APPROVED" && " (log in again if the menu has not changed)"}</p>
                        )}
                        {mayApply && (
                            <form data-testid="request-form" className="grid gap-2 sm:grid-cols-2" onSubmit={(e) => { e.preventDefault(); apply.mutate(new FormData(e.currentTarget)); }}>
                                {[["legalName", "Company legal name"], ["registrationNumber", "Registration number"], ["taxNumber", "Tax number"],
                                    ["city", "City"], ["address", "Address"], ["phone", "Phone"]].map(([name, label]) => (
                                    <input key={name} name={name} required maxLength={200} aria-label={label} placeholder={label} className={inputClass} />
                                ))}
                                <input name="website" aria-label="Website" placeholder="Website (optional)" className={inputClass} />
                                <div className="space-y-1 text-sm sm:col-span-2">
                                    <p>Company document (PDF or image, max 4 MB)</p>
                                    <FileButton label="Choose document" name="document" required accept="application/pdf,image/*" />
                                </div>
                                <Button type="submit" disabled={apply.isPending}>Send request</Button>
                            </form>
                        )}
                    </AccountRow>
                )}

                {user!.role !== "ADMINISTRATOR" && (
                    <AccountRow icon={<Trash2 />} label="Delete account">
                        <p className="page-subtitle">Your personal data is removed and you are signed out. This cannot be undone.</p>
                        <form className="space-y-2" onSubmit={(e) => { e.preventDefault(); remove.mutate(deletePassword); }}>
                            <input aria-label="Password to confirm deletion" type="password" required placeholder="Your password" className={inputClass} value={deletePassword} onChange={(e) => setDeletePassword(e.target.value)} />
                            <Button type="submit" variant="destructive" disabled={remove.isPending}>Delete my account</Button>
                        </form>
                    </AccountRow>
                )}
            </div>
        </section>
    );
};

export const Component = ProfilePage;
