import { useQuery } from "@tanstack/react-query";
import { authService } from "../../services";
import { useAuthStore } from "../../store";
import { AUTH_QUERY_KEYS } from "../../constants";
import type { User } from "../../types";

export const useAuthStatus = () => {
    const { setUser, setIsAuthenticated, user: storeUser, isAuthenticated: storeIsAuthed } = useAuthStore();

    const statusQuery = useQuery<User, Error>({
        queryKey: [AUTH_QUERY_KEYS.STATUS],
        queryFn: async (): Promise<User> => {
            const response = await authService.getStatus();
            if (!response.success || !response.data?.user) {
                console.error("Auth status fetch error:", response.error);
                throw new Error(response.error || "Failed to fetch auth status");
            }
            setUser(response.data.user);
            setIsAuthenticated(true);
            return response.data.user;
        },
        enabled: !storeIsAuthed && !storeUser,
        retry: false
    });

    const derivedIsAuthenticated = storeIsAuthed || !!statusQuery.data || !!storeUser;
    const isReady = storeIsAuthed || Boolean(storeUser) || !(statusQuery.isLoading || statusQuery.isFetching || statusQuery.isPending);

    return {
        user: statusQuery.data ?? storeUser,
        isAuthenticated: derivedIsAuthenticated,
        isReady,
        isLoading: statusQuery.isLoading,
        isFetching: statusQuery.isFetching,
        isSuccess: statusQuery.isSuccess,
        refetch: statusQuery.refetch,
        error: statusQuery.error,
    };
};
