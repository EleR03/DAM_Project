/** UIX VIEW - posted events only; drafts have their own page. */
import { Link } from "react-router-dom";
import { Button } from "@/shared/components/ui/button";
import { ROUTES } from "@/shared/constants";
import { ShowList } from "./components/show-list";

const PublishedPage = () => (
    <section className="page-panel">
        <div className="flex flex-wrap items-center justify-between gap-3">
            <h1 className="page-title">My shows</h1>
            <Button asChild><Link to={ROUTES.NEW_SHOW}>Add show</Link></Button>
        </div>
        <ShowList title="Published" statuses={["PUBLISHED"]} empty="You have no published show." />
        <ShowList title="Finished and cancelled" statuses={["COMPLETED", "CANCELLED"]} empty="Nothing here yet." />
    </section>
);

export const Component = PublishedPage;
