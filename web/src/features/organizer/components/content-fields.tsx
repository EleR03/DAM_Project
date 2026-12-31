import { FileButton } from "@/shared/components/common/file-button";
import { CATEGORIES, inputClass } from "@/shared/constants/categories";

export type Content = { category: string; about: string; image: File | null };

/** Category, description and picture: used for a new show and when editing one. */
export const ContentFields = ({ value, onChange }: { value: Content; onChange: (next: Content) => void }) => (
    <>
        <label className="space-y-1 text-sm">
            <span>Category</span>
            <select name="category" className={inputClass} value={value.category} onChange={(e) => onChange({ ...value, category: e.target.value })}>
                {Object.entries(CATEGORIES).map(([key, label]) => <option key={key} value={key}>{label}</option>)}
            </select>
        </label>
        <div className="space-y-1 text-sm">
            <p>Presentation picture (JPEG, PNG or WEBP, max 2 MB)</p>
            <FileButton label="Choose photo" name="image" accept="image/jpeg,image/png,image/webp" onFile={(image) => onChange({ ...value, image })} />
        </div>
        <label className="space-y-1 text-sm md:col-span-2">
            <span>Description</span>
            <textarea name="about" rows={4} maxLength={4000} className="w-full rounded-md border bg-card p-3 text-sm" value={value.about}
                onChange={(e) => onChange({ ...value, about: e.target.value })} />
        </label>
    </>
);
