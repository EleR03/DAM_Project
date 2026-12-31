/** CONTROLLER LAYER */
import { useMutation, useQuery } from "@tanstack/react-query";
import { toast } from "sonner";
import { errorMessage } from "@/shared/utils/error-message";
import { ProfileService } from "../services/profile.service";

/** Buyer data is requested only for participants (the server refuses it to other roles). */
export const useActivity = (buyer: boolean) => ({
    history: useQuery({ queryKey: ["history"], enabled: buyer, queryFn: () => ProfileService.getHistory() }),
    favorites: useQuery({ queryKey: ["favorites"], enabled: buyer, queryFn: () => ProfileService.getFavorites(), staleTime: 0 }),
    orders: useQuery({ queryKey: ["orders"], enabled: buyer, queryFn: () => ProfileService.getOrders(), staleTime: 0 }),
    requests: useQuery({ queryKey: ["my-requests"], queryFn: () => ProfileService.getRequests() }),
});

export const useProfileAction = <T,>(run: (value: T) => Promise<void>, done: string, after?: () => unknown) =>
    useMutation({
        mutationFn: run,
        onSuccess: () => { toast.success(done); return after?.(); },
        onError: (error) => { toast.error(errorMessage(error, "The operation failed.")); },
    });
