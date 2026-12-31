/** DTO MODEL LAYER */
export type SubscriptionStatus = "TRIAL" | "ACTIVE" | "PAST_DUE" | "GRACE_PERIOD" | "SUSPENDED" | "CANCELLED" | "EXPIRED";

export interface PaymentDto {
    paymentId: number;
    amount: number;
    currency: string;
    paidAt: string;
    periodStart: string;
    periodEnd: string;
}

export interface SubscriptionDto {
    status: SubscriptionStatus;
    price: number;
    currency: string;
    canPublish: boolean;
    periodEnd: string | null;
    cancelAtPeriodEnd: boolean;
    daysOverdue: number;
    simulator: boolean;
    payments: PaymentDto[];
}

export interface SubscriptionRowDto {
    organizerId: number;
    name: string;
    email: string;
    status: SubscriptionStatus;
    lastPaymentAt: string | null;
    periodEnd: string | null;
    daysOverdue: number;
    paid: number;
}
