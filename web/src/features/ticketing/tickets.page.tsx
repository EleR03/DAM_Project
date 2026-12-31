import { useEffect, useState } from "react";
import QRCode from "qrcode";
import { Link } from "react-router-dom";
import { Pager } from "./components/pager";
import { useMyTickets } from "./hooks/useTicketing";

const QrImage = ({ value }: { value: string }) => {
    const [url, setUrl] = useState("");
    useEffect(() => { QRCode.toDataURL(value, { margin: 1, width: 160 }).then(setUrl); }, [value]);
    return url ? <img src={url} alt="Ticket QR code" className="size-32 rounded-md" /> : null;
};

const TicketsPage = () => {
    const [page, setPage] = useState(0);
    const { data, isPending, isError } = useMyTickets(page);

    return (
        <section className="page-panel">
            <h1 className="page-title">My tickets</h1>
            {isPending ? <p className="empty-state">Loading...</p>
                : isError ? <p role="alert" className="empty-state">Tickets could not be loaded.</p>
                    : data.items.length === 0 ? <p className="empty-state">You have no tickets yet.</p>
                        : (
                            <div className="grid grid-cols-2 gap-3 md:grid-cols-4">
                                {data.items.map((ticket) => (
                                    <article key={ticket.ticketId} data-testid="ticket" className="section-block flex flex-col items-center gap-2 p-4 text-center hover:border-brand">
                                        <Link to={`/events/${ticket.eventId}`} className="flex flex-col items-center gap-2">
                                            <QrImage value={ticket.qrToken} />
                                            <h2 className="font-semibold">{ticket.eventTitle}</h2>
                                        </Link>
                                        {/* outside the link, so it can be selected and copied */}
                                        <p className="text-xs text-muted-foreground">Validation token
                                            <span data-testid="token" className="block select-all break-all text-foreground">{ticket.qrToken}</span></p>
                                    </article>
                                ))}
                            </div>
                        )}
            {data && <Pager page={data.page} totalPages={data.totalPages} onChange={setPage} />}
        </section>
    );
};

export const Component = TicketsPage;
