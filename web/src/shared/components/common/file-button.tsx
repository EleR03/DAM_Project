import { useId, useState } from "react";
import { Upload } from "lucide-react";
import { Button } from "@/shared/components/ui/button";

/** A real button in front of the hidden file input; the input stays usable inside forms. */
export const FileButton = ({ label, name, accept, required, onFile }: {
    label: string; name: string; accept: string; required?: boolean; onFile?: (file: File | null) => void;
}) => {
    const id = useId();
    const [fileName, setFileName] = useState("");

    return (
        <span className="flex flex-wrap items-center gap-3">
            <Button type="button" variant="outline" onClick={() => document.getElementById(id)?.click()}>
                <Upload /> {label}
            </Button>
            <span className="text-sm text-muted-foreground">{fileName || "No file chosen"}</span>
            <input id={id} name={name} type="file" accept={accept} required={required} tabIndex={-1} aria-label={label} className="sr-only"
                onChange={(e) => { setFileName(e.target.files?.[0]?.name ?? ""); onFile?.(e.target.files?.[0] ?? null); }} />
        </span>
    );
};
