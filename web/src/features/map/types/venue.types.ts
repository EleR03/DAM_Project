/** DTO MODEL LAYER */
import type { Category } from "@/shared/constants/categories";

export interface VenuePoint {
    id: string;
    name: string;
    address: string;
    category: Category;
    latitude: number;
    longitude: number;
}
