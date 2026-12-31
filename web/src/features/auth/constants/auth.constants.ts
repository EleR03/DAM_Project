const AUTH_APP_NAME = "Elide Events";
const AUTH_COPYRIGHT_YEAR = 2026;

const AUTH_FOOTER_LINKS = [
    "Terms of Service",
    "Privacy Policy",
    "Contact Support",
] as const;

const AUTH_MESSAGES = {
    subtitle: "Sign in to access your account",
} as const;

const AUTH_ASSETS = {
    sculpture: "/arcei.png",
} as const;

const AUTH_CLASSES = {
    formWidth: "w-full",
    fieldShell:
        "flex h-14 w-full items-center gap-3 rounded-md border bg-background px-4 transition-colors focus-within:border-brand",
    fieldInput:
        "h-full min-w-0 flex-1 bg-transparent text-base outline-none placeholder:text-foreground/60 dark:placeholder:text-white/75",
    desktopGradient:
        "bg-[linear-gradient(180deg,#282826_0%,#34515a_46%,#ff80bf_100%)]",
    mobileGradient:
        "bg-[linear-gradient(180deg,#282826_0%,#34515a_50%,#ff80bf_100%)]",
    visualFont:
        "font-['Cinzel_Decorative'] font-bold leading-none tracking-[0.08em]",
} as const;

export {
    AUTH_APP_NAME,
    AUTH_ASSETS,
    AUTH_CLASSES,
    AUTH_COPYRIGHT_YEAR,
    AUTH_FOOTER_LINKS,
    AUTH_MESSAGES,
};
