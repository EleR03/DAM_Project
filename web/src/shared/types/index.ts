export * from "./error.types";
export interface ServiceResult<T> {
    data?: T;
    error?: string;
    success: boolean;
}
