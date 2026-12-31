/** CONTROLLER LAYER */
import { useQuery } from "@tanstack/react-query";
import { VenueService } from "../services/venue.service";

export const useVenues = () =>
    useQuery({ queryKey: ["osm-venues"], queryFn: () => VenueService.getVenues(), staleTime: 24 * 60 * 60 * 1000 });
