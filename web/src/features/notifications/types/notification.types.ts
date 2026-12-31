/** DTO MODEL LAYER */
export interface NotificationDto {
    notificationId: number;
    eventId: number | null;
    link: string | null;
    message: string;
    createdAt: string;
    readAt: string | null;
}
