/** CONTROLLER LAYER */
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { errorMessage } from "@/shared/utils/error-message";
import { SubscriptionService } from "../services/subscription.service";

export const useMySubscription = () =>
    useQuery({ queryKey: ["subscription"], queryFn: () => SubscriptionService.getMine(), staleTime: 0 });

export const useSubscriptionAction = () => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: (run: () => Promise<void>) => run(),
        onSuccess: () => queryClient.invalidateQueries(),
        onError: (error) => { toast.error(errorMessage(error, "The operation failed.")); },
    });
};
