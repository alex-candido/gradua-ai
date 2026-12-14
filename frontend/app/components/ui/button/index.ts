import type { VariantProps } from 'class-variance-authority'
import { cva } from 'class-variance-authority'

export { default as Button } from './Button.vue'

export const buttonVariants = cva(
  'focus-visible:border-ring focus-visible:ring-ring/50 aria-invalid:ring-destructive/20 dark:aria-invalid:ring-destructive/40 aria-invalid:border-destructive dark:aria-invalid:border-destructive/50 rounded-lg border border-transparent bg-clip-padding text-sm font-medium focus-visible:ring-3 aria-invalid:ring-3 active:not-aria-[haspopup]:translate-y-px [&_svg:not([class*=size-])]:size-4 group/button inline-flex shrink-0 items-center justify-center whitespace-nowrap transition-[background-color,box-shadow,filter,color,transform] outline-none select-none disabled:pointer-events-none disabled:opacity-50 [&_svg]:pointer-events-none [&_svg]:shrink-0 [&_[data-icon=inline-end]]:transition-transform hover:[&_[data-icon=inline-end]]:translate-x-0.5',
  {
    variants: {
      variant: {
        default: 'bg-primary text-primary-foreground hover:brightness-115 shadow-[inset_0_1px_8px_rgb(255_255_255/0.2),0_0_0_1px_var(--primary),inset_0_0_0_1.5px_rgb(255_255_255/0.25),0_2px_3px_rgb(15_38_43/0.25)]',
        highlight: 'bg-highlight text-white hover:brightness-105 shadow-[inset_0_1px_8px_rgb(255_255_255/0.25),0_0_0_1px_#e07a16,inset_0_0_0_1.5px_rgb(255_255_255/0.3),0_2px_3px_rgb(120_60_0/0.25)]',
        outline: 'border-border bg-card shadow-[0_1px_3px_rgb(15_76_92/0.08)] hover:bg-muted hover:text-foreground dark:bg-input/30 dark:border-input dark:hover:bg-input/50 aria-expanded:bg-muted aria-expanded:text-foreground',
        secondary: 'bg-secondary text-secondary-foreground shadow-[0_1px_3px_rgb(15_76_92/0.1),0_1px_2px_-1px_rgb(15_76_92/0.1)] hover:bg-secondary/70 aria-expanded:bg-secondary aria-expanded:text-secondary-foreground',
        ghost: 'hover:bg-muted hover:text-foreground dark:hover:bg-muted/50 aria-expanded:bg-muted aria-expanded:text-foreground',
        destructive: 'bg-destructive/10 hover:bg-destructive/20 focus-visible:ring-destructive/20 dark:focus-visible:ring-destructive/40 dark:bg-destructive/20 text-destructive focus-visible:border-destructive/40 dark:hover:bg-destructive/30',
        success: 'bg-success-soft text-success hover:bg-success/20',
        warning: 'bg-highlight-soft text-[#b85f0c] hover:bg-highlight/25',
        link: 'text-primary underline-offset-4 hover:underline',
      },
      size: {
        'default': 'h-10 gap-2 px-4 in-data-[slot=button-group]:rounded-md has-data-[icon=inline-end]:pr-3 has-data-[icon=inline-start]:pl-3',
        'xs': 'h-7 gap-1 rounded-[min(var(--radius-md),8px)] px-2.5 text-xs in-data-[slot=button-group]:rounded-md has-data-[icon=inline-end]:pr-1.5 has-data-[icon=inline-start]:pl-1.5 [&_svg:not([class*=size-])]:size-3',
        'sm': 'h-8 gap-1.5 rounded-md px-3 in-data-[slot=button-group]:rounded-md has-data-[icon=inline-end]:pr-1.5 has-data-[icon=inline-start]:pl-1.5',
        'lg': 'h-11 gap-2 px-5 text-base has-data-[icon=inline-end]:pr-4 has-data-[icon=inline-start]:pl-4',
        'icon': 'size-10',
        'icon-xs': 'size-6 rounded-[min(var(--radius-md),8px)] in-data-[slot=button-group]:rounded-md [&_svg:not([class*=size-])]:size-3',
        'icon-sm': 'size-8 rounded-[min(var(--radius-md),10px)] in-data-[slot=button-group]:rounded-md',
        'icon-lg': 'size-11',
      },
    },
    defaultVariants: {
      variant: 'default',
      size: 'default',
    },
  },
)
export type ButtonVariants = VariantProps<typeof buttonVariants>
