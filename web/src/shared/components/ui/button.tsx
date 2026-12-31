import * as React from "react";
import { Slot } from "@radix-ui/react-slot";
import { cva, type VariantProps } from "class-variance-authority";

import { cn } from "@/shared/utils";

const baseButtonStyles = [
  "inline-flex items-center justify-center",
  "gap-2 whitespace-nowrap rounded-lg",
  "text-sm font-medium transition-[background-color,border-color,color,box-shadow,transform]",
  "hover:cursor-pointer active:translate-y-px",
  "disabled:pointer-events-none disabled:opacity-50",
  "[&_svg]:pointer-events-none [&_svg:not([class*='size-'])]:size-4 shrink-0 [&_svg]:shrink-0",
  "outline-none focus-visible:border-ring focus-visible:ring-ring/40 focus-visible:ring-[3px]",
  "aria-invalid:ring-destructive/20 dark:aria-invalid:ring-destructive/40 aria-invalid:border-destructive",
];

const buttonVariants = cva(baseButtonStyles, {
  variants: {
    variant: {
      default:
        "border border-transparent bg-primary text-primary-foreground shadow-[0_1px_2px_rgba(17,12,24,0.12)] hover:bg-primary/95",
      secondary:
        "border border-transparent bg-secondary text-secondary-foreground hover:bg-secondary/88",
      destructive:
        "border border-transparent bg-destructive text-white hover:bg-destructive/92 focus-visible:ring-destructive/20 dark:bg-destructive/60",
      outline:
        "border border-border/80 bg-card text-foreground shadow-[0_1px_2px_rgba(17,12,24,0.03)] hover:bg-accent/60 hover:text-accent-foreground",
      ghost:
        "bg-transparent text-foreground hover:bg-accent/55 hover:text-accent-foreground",
      underline:
        "bg-transparent p-0 text-primary shadow-none hover:underline underline-offset-4",
    },
    size: {
      default: "h-9 px-4 py-2 has-[>svg]:px-3",
      sm: "h-7 rounded-lg gap-1.5 px-3 has-[>svg]:px-2.5",
      lg: "h-11 rounded-lg px-6 has-[>svg]:px-4",
      icon: "size-9",
    },
  },
  defaultVariants: {
    variant: "default",
    size: "default",
  },
});

function Button({
  className,
  variant,
  size,
  asChild = false,
  ...props
}: React.ComponentProps<"button"> &
  VariantProps<typeof buttonVariants> & {
    asChild?: boolean;
  }) {
  const Comp = asChild ? Slot : "button";

  return (
    <Comp
      data-slot="button"
      className={cn(buttonVariants({ variant, size, className }))}
      {...props}
    />
  );
}

export { Button, buttonVariants };
