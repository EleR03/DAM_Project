/** CONTROLLER LAYER */
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { errorMessage } from "@/shared/utils/error-message";
import { OrganizerService } from "../services/organizer.service";

export const useOrganizer = (organizerId: number) => {
    const queryClient = useQueryClient();
    const action = <T,>(run: (value: T) => Promise<void>, done: string) => ({
        mutationFn: run,
        onSuccess: () => { toast.success(done); return queryClient.invalidateQueries(); },
        onError: (error: unknown) => { toast.error(errorMessage(error, "The operation failed.")); },
    });

    return {
        halls: useQuery({ queryKey: ["halls"], queryFn: () => OrganizerService.getHalls() }),
        models: useQuery({ queryKey: ["hall-models"], queryFn: () => OrganizerService.getModels() }),
        shows: useQuery({ queryKey: ["my-shows", organizerId], queryFn: () => OrganizerService.getMyShows(organizerId) }),
        createHall: useMutation(action(OrganizerService.createHall.bind(OrganizerService), "Hall created.")),
        createShow: useMutation(action(OrganizerService.createShow.bind(OrganizerService), "Show saved as draft.")),
        cancel: useMutation(action(OrganizerService.cancel.bind(OrganizerService), "Show cancelled.")),
        removeDraft: useMutation(action(OrganizerService.removeDraft.bind(OrganizerService), "Draft deleted.")),
        saveContent: useMutation(action((v: { eventId: number; category: string; about: string; image: File | null }) =>
            OrganizerService.saveContent(v.eventId, v.category, v.about, v.image), "Saved.")),
        publish: useMutation(action(OrganizerService.publish.bind(OrganizerService), "Show published.")),
    };
};
