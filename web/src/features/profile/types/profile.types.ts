/** DTO MODEL LAYER */
import type { Category } from "@/shared/constants/categories";

export interface EventCardDto {
    eventId: number;
    title: string;
    category: Category | null;
    startAt: string;
    status: string;
    lastViewedAt: string;
    viewCount: number;
}

export interface OrderHistoryDto {
    orderId: number;
    title: string;
    total: number;
    currency: string;
    status: string;
}

export interface OrganizerRequestDto {
    applicationId: number;
    legalName: string;
    registrationNumber: string;
    taxNumber: string;
    city: string;
    address: string;
    phone: string;
    website: string | null;
    status: "PENDING" | "APPROVED" | "REJECTED";
    rejectionReason: string | null;
    email?: string;
    documentName: string;
}
