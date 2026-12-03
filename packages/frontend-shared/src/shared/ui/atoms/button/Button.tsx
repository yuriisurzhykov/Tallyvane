import type { ReactNode } from "react";
import type { ButtonProps as BaseButtonProps } from "@base-ui/react/button";
import { Button as BaseButton } from "@base-ui/react/button";
import { Spinner } from "../spinner";

export type ButtonTone = "primary" | "neutral" | "ghost" | "danger";
export type ButtonSize = "sm" | "md" | "lg";
export type ButtonShape = "control" | "pill";

/**
 * A tone and how it is drawn. Only the combinations the design has are expressible: `neutral` can be dashed (an
 * invitation to add something), `danger` can be outlined (a destructive act that is not the main one).
 */
export type ButtonLook =
    | { readonly tone: "primary" | "ghost"; readonly appearance?: never }
    | { readonly tone: "neutral"; readonly appearance?: "dashed" }
    | { readonly tone: "danger"; readonly appearance?: "outline" };

export interface ButtonBaseProps {
    /** @default "md" */
    readonly size?: ButtonSize;
    /** @default "control" */
    readonly shape?: ButtonShape;
    /** Takes the full width of its container. */
    readonly block?: boolean;
    /**
     * Disables the button and swaps the leading slot for an inline spinner,
     * with `aria-busy` announcing the state to assistive tech.
     * @default false
     */
    readonly loading?: boolean;
    /**
     * Percent done of the work this button started. Draws a bar along its bottom edge and keeps the button busy
     * and disabled. The bar is decoration: say what is happening in the label.
     */
    readonly progress?: number;
    readonly leadingIcon?: ReactNode;
    readonly trailingIcon?: ReactNode;
    /** The label. */
    readonly children: ReactNode;
    readonly className?: string;
}

/** A button with no tone is unstyled by accident, not by choice — no ambient default, same reasoning as `Dot`'s `tone`. */
export type ButtonOwnProps = ButtonBaseProps & ButtonLook;

/**
 * `@base-ui/react/button`'s own props, minus the fields this component
 * redeclares with a narrower type (`children` is required here; `className`
 * is a plain string, not Base UI's `string | ((state) => string)` form,
 * since no caller in this codebase needs the function form yet — YAGNI).
 */
export type ButtonProps = ButtonOwnProps & Omit<BaseButtonProps, "children" | "className">;

const BASE_CLASS =
    "relative inline-flex items-center justify-center gap-inline-tight overflow-hidden py-inline text-body-strong transition-hover focus-visible:focus-ring data-[disabled]:opacity-60 data-[disabled]:cursor-not-allowed";

/** `h-(--control-height-*)`, per `semantic/control.ts` — the adapter exposes these as CSS variables, not generated `h-sm`/`h-md`/`h-lg` utilities, so a control reads its own height through this arbitrary-value form rather than a raw dimension. */
const SIZE_CLASS: Record<ButtonSize, string> = {
    sm: "h-(--control-height-sm) px-stack",
    md: "h-(--control-height-md) px-stack",
    lg: "h-(--control-height-lg) px-group-gap",
};

const CONTROL_RADIUS: Record<ButtonSize, string> = {
    sm: "rounded-control",
    md: "rounded-control",
    lg: "rounded-control-large",
};

/**
 * `neutral` has no background of its own (matches the "Secondary action" swatch in
 * `frontend-web/app/storybook/page.tsx`), so it reads as a bordered button over whatever surface it sits on.
 * Solid `danger` is the one tone that owns a real background: `statusDanger` is deep enough to carry
 * `textOnSolid`. No hover/pressed shade exists for it in the token set, so state feedback comes from opacity
 * rather than a new colour role. `neutral-dashed` and `danger-outline` are the two `appearance` variants.
 */
const LOOK_CLASS = {
    primary: "bg-interactive-primary text-text-on-accent hover:bg-interactive-primary-hover active:bg-interactive-primary-pressed",
    neutral: "border border-border-default text-text-primary hover:bg-surface-row-hover active:bg-surface-selected",
    "neutral-dashed": "border border-dashed border-border-strong text-text-primary hover:bg-surface-row-hover active:bg-surface-selected",
    ghost: "text-text-primary hover:bg-surface-row-hover active:bg-surface-selected",
    danger: "bg-status-danger text-text-on-solid hover:opacity-90 active:opacity-80",
    "danger-outline": "border border-border-default text-status-danger-text hover:bg-status-danger-subtle active:bg-status-danger-subtle",
} as const;

function lookKey(look: ButtonLook): keyof typeof LOOK_CLASS {
    if (look.appearance === "dashed") return "neutral-dashed";
    if (look.appearance === "outline") return "danger-outline";
    return look.tone;
}

/**
 * Tier 0 — behaviour is Base UI's real `Button` primitive (ADR-031):
 * keyboard activation (Enter/Space) and disabled semantics both work
 * correctly even when `render` swaps the element for a non-`<button>` (an
 * anchor via `nativeButton={false}`), which a bare `useRender` call would
 * not get for free. This component supplies only tokens and the smaller
 * public surface on top of it.
 */
export function Button({
    tone,
    appearance,
    size = "md",
    shape = "control",
    block = false,
    loading = false,
    progress,
    leadingIcon,
    trailingIcon,
    children,
    className,
    disabled = false,
    ...rest
}: ButtonProps) {
    const isBusy = loading || progress !== undefined;
    const classNames = [
        BASE_CLASS,
        SIZE_CLASS[size],
        shape === "pill" ? "rounded-pill" : CONTROL_RADIUS[size],
        LOOK_CLASS[lookKey({ tone, appearance } as ButtonLook)],
        block ? "w-full" : undefined,
        className,
    ];

    return (
        <BaseButton
            disabled={ disabled || isBusy }
            className={ classNames.filter(Boolean).join(" ") }
            { ...(isBusy ? { "aria-busy": true as const } : {}) }
            { ...rest }
        >
            { loading ? <Spinner size={ size }/> : leadingIcon }
            { children }
            { loading ? null : trailingIcon }
            { progress === undefined ? null : (
                <span
                    aria-hidden="true"
                    data-progress=""
                    className="absolute bottom-0 left-0 h-inline-tight bg-current transition-geometry"
                    style={ { width: `${ String(Math.min(100, Math.max(0, progress))) }%` } }
                />
            ) }
        </BaseButton>
    );
}
