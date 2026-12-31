import { z } from "zod";

const email = z.string().trim().email("Enter a valid email address.");

export const loginSchema = z.object({
    email,
    password: z.string().min(1, "Enter your password."),
});

export const signupSchema = z
    .object({
        firstName: z.string().trim().min(1, "Enter your first name.").max(80, "First name is too long."),
        lastName: z.string().trim().min(1, "Enter your last name.").max(80, "Last name is too long."),
        email,
        password: z
            .string()
            .regex(/^(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{8,72}$/,
                "Use at least 8 characters, one uppercase letter, one number, and one special character."),
        confirmPassword: z.string(),
    })
    .refine((values) => values.password === values.confirmPassword, {
        message: "Passwords do not match.",
        path: ["confirmPassword"],
    });
