import { Auth } from "./components/main/auth";
import { useLocation } from "react-router-dom";
import { ROUTES } from "@/shared/constants";

const Main = () => {
    const { pathname } = useLocation();
    const mode = pathname === ROUTES.SIGN_UP
        ? "signup"
        : pathname === ROUTES.FORGOT_PASSWORD
            ? "forgot"
            : pathname === ROUTES.LOGIN || pathname === ROUTES.ORGANIZER_LOGIN || pathname === ROUTES.ADMIN_LOGIN ? "login" : "role";
    const selectedRole = pathname.startsWith(ROUTES.ORGANIZER_LOGIN) ? "ORGANIZER"
        : pathname === ROUTES.ADMIN_LOGIN ? "ADMINISTRATOR" : "PARTICIPANT";

    return <Auth mode={mode} selectedRole={selectedRole} />;
};

export default Main;
