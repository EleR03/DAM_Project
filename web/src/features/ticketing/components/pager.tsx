import { Button } from "@/shared/components/ui/button";

export const Pager = ({ page, totalPages, onChange }: { page: number; totalPages: number; onChange: (page: number) => void }) =>
    totalPages > 1 ? (
        <nav aria-label="Pages" className="flex items-center justify-center gap-3 text-sm">
            <Button variant="outline" size="sm" disabled={page === 0} onClick={() => onChange(page - 1)}>Previous</Button>
            <span>{page + 1} / {totalPages}</span>
            <Button variant="outline" size="sm" disabled={page + 1 >= totalPages} onClick={() => onChange(page + 1)}>Next</Button>
        </nav>
    ) : null;
