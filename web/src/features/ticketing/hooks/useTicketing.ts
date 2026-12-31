/** CONTROLLER LAYER - server state for the ticketing screens. */
import { keepPreviousData, useQuery } from "@tanstack/react-query";
import type { ShowtimeFilters } from "../types/ticketing.types";
import { TicketingService } from "../services/ticketing.service";

export const useShowtimes = (filters: ShowtimeFilters) =>
    useQuery({
        queryKey: ["showtimes", filters],
        queryFn: () => TicketingService.getShowtimes(filters),
        placeholderData: keepPreviousData,
    });

/** Refreshed every 10 seconds, so seats taken by other people show up. */
export const useSeatMap = (eventId: number) =>
    useQuery({
        queryKey: ["seatmap", eventId],
        queryFn: () => TicketingService.getSeatMap(eventId),
        refetchInterval: 10_000,
    });

export const useOrder = (orderId: number) =>
    useQuery({ queryKey: ["order", orderId], queryFn: () => TicketingService.getOrder(orderId), staleTime: 0 });

export const useMyTickets = (page: number) =>
    useQuery({ queryKey: ["tickets", page], queryFn: () => TicketingService.getMyTickets(page) });

export const useLocations = () =>
    useQuery({ queryKey: ["locations"], queryFn: () => TicketingService.getLocations(), staleTime: 0 });
