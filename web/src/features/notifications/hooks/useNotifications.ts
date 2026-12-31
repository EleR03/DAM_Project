/** CONTROLLER LAYER */
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { errorMessage } from "@/shared/utils/error-message";
import { NotificationService } from "../services/notification.service";

/** Checked every 30 seconds. */
export const useNotifications = () => {
    const queryClient = useQueryClient();
    const list = useQuery({ queryKey: ["notifications"], queryFn: () => NotificationService.getAll(), refetchInterval: 30_000, staleTime: 0 });
    const readAll = useMutation({
        mutationFn: () => NotificationService.readAll(),
        onSuccess: () => queryClient.invalidateQueries({ queryKey: ["notifications"] }),
    });
    return { list, readAll, unread: list.data?.filter((n) => !n.readAt).length ?? 0 };
};

export const useSubscriptions = (enabled: boolean) => {
    const queryClient = useQueryClient();
    const current = useQuery({ queryKey: ["subscriptions"], enabled, queryFn: () => NotificationService.getSubscriptions() });
    const save = useMutation({
        mutationFn: (categories: string[]) => NotificationService.subscribe(categories),
        onSuccess: () => queryClient.invalidateQueries({ queryKey: ["subscriptions"] }),
        onError: (error) => { toast.error(errorMessage(error, "Could not save the preferences.")); },
    });
    return { current, save };
};
