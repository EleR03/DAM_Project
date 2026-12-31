import {
    AUTH_APP_NAME,
    AUTH_COPYRIGHT_YEAR,
    AUTH_FOOTER_LINKS,
} from "@/features/auth/constants";

const AuthFooter = () => {
    return (
        <div className="py-6 text-center text-xs text-foreground/70 dark:text-white/75">
            <div className="mb-3 flex justify-center space-x-6">
                {AUTH_FOOTER_LINKS.map((label) => (
                    <a
                        key={label}
                        href="#"
                        className="transition-colors duration-200 underline-offset-4 hover:text-white hover:underline"
                    >
                        {label}
                    </a>
                ))}
            </div>
            <p className="text-foreground/60 dark:text-white/70">
                © {AUTH_COPYRIGHT_YEAR} {AUTH_APP_NAME}. All rights reserved.
            </p>
        </div>
    );
};

export { AuthFooter };
