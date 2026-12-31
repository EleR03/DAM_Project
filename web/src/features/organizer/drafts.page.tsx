import { Link } from "react-router-dom";
import { useMySubscription } from "@/features/subscription/hooks/useSubscription";
import { ROUTES } from "@/shared/constants";
import { ShowList } from "./components/show-list";

const DraftsPage = () => {
    const subscription = useMySubscription().data;

    return (
    <section className="page-panel">
        <h1 className="page-title">Drafts</h1>
        {subscription && !subscription.canPublish && (
            <p data-testid="needs-subscription" className="section-block p-3 text-sm">
                Publishing needs a subscription. <Link className="text-brand underline" to={ROUTES.SUBSCRIPTION}>Open subscription</Link>
            </p>
        )}
        <ShowList title="Waiting to be published" statuses={["DRAFT"]} empty="No drafts." />
    </section>
    );
};

export const Component = DraftsPage;
