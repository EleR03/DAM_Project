/** CONTROLLER LAYER */
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { errorMessage } from "@/shared/utils/error-message";

/** Each tab loads only its own data. */
export const useAdminData = <T,>(key: unknown[], load: () => Promise<T>) =>
    useQuery({ queryKey: ["admin", ...key], queryFn: load, staleTime: 0 });

export const useAdminAction = () => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: (run: () => Promise<void>) => run(),
        onSuccess: () => queryClient.invalidateQueries({ queryKey: ["admin"] }),
        onError: (error) => { toast.error(errorMessage(error, "The operation failed.")); },
    });
};
