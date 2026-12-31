import { Logo } from "@/shared/components/common/logo";
import { Button } from "@/shared/components/ui/button";
import { cn } from "@/shared/utils/cn";
import type React from "react";
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { ArrowLeft, Mail, Ticket, CalendarPlus, Eye, EyeOff, Shield } from "lucide-react";
import { toast } from "sonner";
import { loginSchema, signupSchema } from "./auth.validation";
import {
    AUTH_APP_NAME,
    AUTH_CLASSES,
} from "@/features/auth/constants";
import { authService } from "@/features/auth/services";
import { useAuthStore } from "@/features/auth/store";
import { ROUTES } from "@/shared/constants";

type AuthMode = "forgot" | "login" | "role" | "signup";
type AuthRole = "PARTICIPANT" | "ORGANIZER" | "ADMINISTRATOR";
type ForgotStep = "email" | "password";

interface AuthFormProps {
    mode?: AuthMode;
    selectedRole?: AuthRole;
}

interface AuthFieldProps {
    autoComplete?: string;
    icon?: React.ReactNode;
    name: string;
    placeholder: string;
    type: "email" | "password" | "text";
    value: string;
    onChange: (value: string) => void;
}

const authSecondaryText = "text-[#12022B]";
const authHintText = "text-foreground/70 dark:text-white/75";
const authLinkText = "text-[#12022B] hover:underline";
const authPrimaryButton = "h-13 w-full rounded-md bg-[#12022B] text-base font-medium text-white hover:bg-[#12022B]/92";

const AuthField = ({
    autoComplete,
    icon,
    name,
    onChange,
    placeholder,
    type,
    value,
}: AuthFieldProps) => {
    const [visible, setVisible] = useState(false);

    return (
    <div className={cn(AUTH_CLASSES.fieldShell, "border-white/40")}>
        {icon && <span className="text-foreground/60 dark:text-white/75 [&_svg]:size-4">{icon}</span>}
        <input
            aria-label={placeholder}
            required
            name={name}
            type={type === "password" && visible ? "text" : type}
            autoComplete={autoComplete}
            value={value}
            onChange={(event) => onChange(event.target.value)}
            className={AUTH_CLASSES.fieldInput}
            placeholder={placeholder}
        />
        {type === "password" && (
            <button type="button" onClick={() => setVisible(!visible)} aria-label={visible ? "Hide password" : "Show password"} className="text-foreground/60 [&_svg]:size-4">
                {visible ? <EyeOff /> : <Eye />}
            </button>
        )}
    </div>
    );
};

const RoleOption = ({
    description,
    icon,
    label,
    onClick,
}: {
    description: string;
    icon: React.ReactElement;
    label: string;
    onClick: () => void;
}) => (
    <button
        type="button"
        onClick={onClick}
        className="grid min-h-28 gap-4 rounded-xl border border-white/40 bg-background/85 p-5 text-left transition hover:border-brand hover:bg-brand/10"
    >
        <span className="grid size-11 place-items-center rounded-full bg-brand/15 text-brand [&_svg]:size-5">
            {icon}
        </span>
        <span>
            <span className="block text-lg font-semibold">{label}</span>
            <span className={cn("mt-1.5 block text-sm leading-5", authHintText)}>{description}</span>
        </span>
    </button>
);

const BackButton = ({ to }: { to: string }) => {
    const navigate = useNavigate();

    return (
        <button
            type="button"
            onClick={() => navigate(to)}
            className={cn("absolute left-6 top-6 hover:text-foreground dark:hover:text-white", authSecondaryText)}
            aria-label="Back"
        >
            <ArrowLeft className="size-5" />
        </button>
    );
};

const AuthForm = ({ mode = "role", selectedRole = "PARTICIPANT" }: AuthFormProps) => {
    const navigate = useNavigate();
    const setUser = useAuthStore((state) => state.setUser);
    const resetToken = new URLSearchParams(window.location.search).get("token") ?? "";
    const forgotStep: ForgotStep = resetToken ? "password" : "email";
    const [loginValues, setLoginValues] = useState({ email: "", password: "" });
    const [signupValues, setSignupValues] = useState({ firstName: "", lastName: "", email: "", password: "", confirmPassword: "" });
    const [signupErrors, setSignupErrors] = useState<Partial<Record<"confirmPassword" | "email" | "password", string>>>({});
    const [forgotValues, setForgotValues] = useState({ email: "", password: "", confirmPassword: "" });
    const [forgotError, setForgotError] = useState("");
    const loginRoute = selectedRole === "ORGANIZER" ? ROUTES.ORGANIZER_LOGIN
        : selectedRole === "ADMINISTRATOR" ? ROUTES.ADMIN_LOGIN : ROUTES.LOGIN;
    const roleName = { PARTICIPANT: "Participant", ORGANIZER: "Organizer", ADMINISTRATOR: "Administrator" }[selectedRole];

    const handleLogin = async (event: React.FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        const parsed = loginSchema.safeParse(loginValues);
        if (!parsed.success) {
            toast.error(parsed.error.issues[0].message);
            return;
        }
        const response = await authService.login({ ...parsed.data, role: selectedRole });
        if (!response.success || !response.data?.user) {
            toast.error(response.error || "Login failed.");
            return;
        }
        setUser(response.data.user);
        navigate(ROUTES.EVENTS, { replace: true }); // every role starts on the events page
    };

    const handleSignup = async (event: React.FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        const parsed = signupSchema.safeParse(signupValues);
        if (!parsed.success) {
            const nextErrors: typeof signupErrors = {};
            for (const issue of parsed.error.issues) {
                const field = issue.path[0];
                if (field === "email" || field === "password" || field === "confirmPassword") nextErrors[field] = issue.message;
                else toast.error(issue.message);
            }
            setSignupErrors(nextErrors);
            return;
        }

        setSignupErrors({});
        const { firstName, lastName, email, password } = signupValues;
        const response = await authService.signup({ firstName, lastName, email, password, role: "PARTICIPANT" });
        if (!response.success) {
            if (response.error?.toLowerCase().includes("email already exists")) {
                setSignupErrors({ email: "An account with this email already exists." });
                return;
            }
            toast.error(response.error || "Account could not be created.");
            return;
        }
        toast.success(response.data?.message || "Account created. Please log in.");
        navigate(loginRoute, { replace: true });
    };

    const handleForgot = async (event: React.FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        setForgotError("");

        if (forgotStep === "email") {
            const response = await authService.forgotPassword({ email: forgotValues.email });
            if (!response.success) {
                setForgotError(response.error || "Could not send the reset link.");
                return;
            }
            toast.success(response.data?.message || "Reset instructions sent.");
            return;
        }

        if (forgotValues.password !== forgotValues.confirmPassword) {
            setForgotError("Passwords do not match.");
            return;
        }
        const response = await authService.resetPassword({ newPassword: forgotValues.password, token: resetToken });
        if (!response.success) {
            setForgotError(response.error || "Password reset failed.");
            return;
        }
        toast.success(response.data?.message || "Password reset. You can log in now.");
        navigate(ROUTES.LOGIN, { replace: true });
    };

    return (
        <div
            className={cn(
                "relative mx-auto flex w-[88vw] max-w-[31rem] flex-col gap-8 px-1 py-8 sm:px-2 sm:py-9 lg:max-w-[32.5rem]",
            )}
        >
            {mode === "role" ? (
                <div className="flex flex-col gap-3 text-center">
                    <h1 className="text-[#12022B] dark:text-[#F0EBFF]"><Logo stacked /></h1>
                    <p className={cn("text-[15px]", authSecondaryText)}>Choose how you want to continue.</p>
                </div>
            ) : (
                <>
                    <BackButton to={mode === "signup" ? loginRoute : ROUTES.AUTH} />
                    <div className="flex flex-col gap-3 pt-2 text-center">
                        {mode === "login" ? (
                            <div className="flex flex-wrap items-center justify-center gap-x-2 gap-y-1">
                                <h1 className="text-[30px] font-semibold leading-tight text-[#12022B]">Welcome to</h1>
                                <h1 className="text-[30px] font-semibold leading-tight text-[#F0EBFF]">{AUTH_APP_NAME}</h1>
                            </div>
                        ) : (
                            <h1 className="text-[30px] font-semibold leading-tight text-[#12022B]">{mode === "signup" ? "Create account" : "Forgot password"}</h1>
                        )}
                        <p className={cn("text-[15px]", authSecondaryText)}>
                            {mode === "signup"
                                ? "Create your account"
                                : mode === "forgot" ? "We will help you get back in"
                                    : mode === "login" ? `${roleName} login` : "Choose how you want to continue."}
                        </p>
                    </div>
                </>
            )}

            {mode === "role" && (
                <>
                    <div className={cn("mx-auto grid gap-4 sm:grid-cols-3", AUTH_CLASSES.formWidth)}>
                        <RoleOption
                            description="Discover events and buy tickets."
                            icon={<Ticket />}
                            label="Participant"
                            onClick={() => navigate(ROUTES.LOGIN)}
                        />
                        <RoleOption
                            description="Create events and validate tickets."
                            icon={<CalendarPlus />}
                            label="Organizer"
                            onClick={() => navigate(ROUTES.ORGANIZER_LOGIN)}
                        />
                        <RoleOption
                            description="Approve organizers and manage the platform."
                            icon={<Shield />}
                            label="Administrator"
                            onClick={() => navigate(ROUTES.ADMIN_LOGIN)}
                        />
                    </div>
                </>
            )}

            {mode === "login" && (
                <form noValidate className={cn("mx-auto space-y-5 pt-1", AUTH_CLASSES.formWidth)} onSubmit={handleLogin}>
                    <AuthField
                        autoComplete="email"
                        name="email"
                        type="email"
                        placeholder="you@example.com"
                        value={loginValues.email}
                        onChange={(email) => setLoginValues((values) => ({ ...values, email }))}
                    />
                    <AuthField
                        autoComplete="current-password"
                        name="password"
                        type="password"
                        placeholder="Enter your password"
                        value={loginValues.password}
                        onChange={(password) => setLoginValues((values) => ({ ...values, password }))}
                    />
                    <Button type="submit" className={authPrimaryButton}>Log in</Button>
                    <div className="space-y-3 pt-2 text-center text-sm">
                        {selectedRole === "ADMINISTRATOR"
                            ? <p className={authHintText}>Administrator accounts are created by the system; there is no sign up.</p>
                            : selectedRole === "ORGANIZER"
                                ? <p className={authHintText}>No organizer sign up: log in as participant and choose Profile → Become an organizer.</p>
                                : <p className={authSecondaryText}>Don&apos;t have an account? <Link className={authLinkText} to={ROUTES.SIGN_UP}>Sign up</Link></p>}
                        <p><Link className={authLinkText} to={ROUTES.AUTH}>Not a {roleName.toLowerCase()}? Choose another login</Link></p>
                        <Link className={cn("inline-block", authLinkText)} to={ROUTES.FORGOT_PASSWORD}>
                            Forgot password?
                        </Link>
                    </div>
                </form>
            )}

            {mode === "signup" && (
                <form noValidate className={cn("mx-auto space-y-5 pt-1", AUTH_CLASSES.formWidth)} onSubmit={handleSignup}>
                    <AuthField autoComplete="given-name" name="firstName" type="text" placeholder="First name" value={signupValues.firstName} onChange={(firstName) => setSignupValues((values) => ({ ...values, firstName }))} />
                    <AuthField autoComplete="family-name" name="lastName" type="text" placeholder="Last name" value={signupValues.lastName} onChange={(lastName) => setSignupValues((values) => ({ ...values, lastName }))} />
                    <div className="space-y-2">
                        <AuthField
                            name="email"
                            type="email"
                            placeholder="Email"
                            value={signupValues.email}
                            onChange={(email) => {
                                setSignupErrors((errors) => ({ ...errors, email: undefined }));
                                setSignupValues((values) => ({ ...values, email }));
                            }}
                        />
                        {signupErrors.email && (
                            <p className="text-xs text-destructive">
                                {signupErrors.email}{" "}
                                <Link className={authLinkText} to={loginRoute}>
                                    Log in
                                </Link>
                            </p>
                        )}
                    </div>
                    <div className="space-y-2">
                        <AuthField
                            name="password"
                            type="password"
                            placeholder="Password"
                            value={signupValues.password}
                            onChange={(password) => {
                                setSignupErrors((errors) => ({ ...errors, password: undefined }));
                                setSignupValues((values) => ({ ...values, password }));
                            }}
                        />
                        {signupErrors.password && <p className="text-xs text-destructive">{signupErrors.password}</p>}
                    </div>
                    <div className="space-y-2">
                        <AuthField
                            name="confirmPassword"
                            type="password"
                            placeholder="Confirm Password"
                            value={signupValues.confirmPassword}
                            onChange={(confirmPassword) => {
                                setSignupErrors((errors) => ({ ...errors, confirmPassword: undefined }));
                                setSignupValues((values) => ({ ...values, confirmPassword }));
                            }}
                        />
                        {signupErrors.confirmPassword && <p className="text-xs text-destructive">{signupErrors.confirmPassword}</p>}
                    </div>
                    <Button type="submit" className={authPrimaryButton}>
                        Create Account
                    </Button>
                    <p className={cn("pt-1 text-center text-sm", authSecondaryText)}>
                        Already have an account? <Link className={authLinkText} to={loginRoute}>Log in</Link>
                    </p>
                </form>
            )}

            {mode === "forgot" && (
                <form noValidate className={cn("mx-auto space-y-5 pt-1", AUTH_CLASSES.formWidth)} onSubmit={handleForgot}>
                    {forgotStep === "email" && (
                        <>
                            <AuthField icon={<Mail />} name="email" type="email" placeholder="Email" value={forgotValues.email} onChange={(email) => setForgotValues((values) => ({ ...values, email }))} />
                            <p className={cn("text-sm", authHintText)}>We will send a reset link to your email.</p>
                        </>
                    )}
                    {forgotStep === "password" && (
                        <>
                            <AuthField name="password" type="password" placeholder="New password" value={forgotValues.password} onChange={(password) => setForgotValues((values) => ({ ...values, password }))} />
                            <AuthField name="confirmPassword" type="password" placeholder="Confirm new password" value={forgotValues.confirmPassword} onChange={(confirmPassword) => setForgotValues((values) => ({ ...values, confirmPassword }))} />
                        </>
                    )}
                    {forgotError && <p className="text-sm text-destructive">{forgotError}</p>}
                    <Button type="submit" className={authPrimaryButton}>
                        {forgotStep === "email" ? "Send reset link" : "Reset password"}
                    </Button>
                    <p className={cn("pt-1 text-center text-sm", authSecondaryText)}>
                        Remembered it? <Link className={authLinkText} to={ROUTES.LOGIN}>Log in</Link>
                    </p>
                </form>
            )}
        </div>
    );
};

export { AuthForm };
export type { AuthFormProps };
