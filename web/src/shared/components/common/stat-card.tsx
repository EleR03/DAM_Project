export const StatCard = ({ label, value }: { label: string; value: string | number }) => (
    <div className="section-block p-4 text-center">
        <p className="text-2xl font-semibold text-brand">{value}</p>
        <p className="text-sm text-muted-foreground">{label}</p>
    </div>
);
