import type { ComponentProps, ReactNode } from "react";
import { Chip, type ChipOwnProps } from "../chip";

/** No `size`: the small chip is below the 24px target a pressable thing needs (WCAG 2.2). */
export interface ChipButtonOwnProps extends Omit<ChipOwnProps, "size" | "children"> {
    readonly children: ReactNode;
    /** Hints at what pressing does, such as a chevron on a status that can be changed. Decorative. */
    readonly trailingIcon?: ReactNode;
}

export type ChipButtonProps = ChipButtonOwnProps & Omit<ComponentProps<"button">, keyof ChipButtonOwnProps>;

const BUTTON_CLASS =
    "cursor-pointer transition-hover hover:opacity-80 focus-visible:focus-ring disabled:cursor-not-allowed disabled:opacity-60";

/**
 * A `Chip` that does something when pressed: change a status, sign out a device. A real `<button>`; pass
 * `aria-label` when the word alone does not say what happens.
 */
export function ChipButton({ trailingIcon, children, className, type = "button", tone, treatment, shape, fixedWidth, dot, ...props }: ChipButtonProps) {
    return (
        <Chip
            tone={ tone }
            { ...(treatment ? { treatment } : {}) }
            { ...(shape ? { shape } : {}) }
            { ...(fixedWidth ? { fixedWidth } : {}) }
            { ...(dot ? { dot } : {}) }
            className={ [BUTTON_CLASS, className].filter(Boolean).join(" ") }
            render={ <button type={ type } { ...props }/> }
        >
            { children }
            { trailingIcon }
        </Chip>
    );
}
