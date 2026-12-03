import type { ReactNode } from "react";
import { Toggle as BaseToggle } from "@base-ui/react/toggle";
import type { ToggleProps as BaseToggleProps } from "@base-ui/react/toggle";
import { Dot, type DotTone } from "../dot";

export type ToggleSize = "md" | "lg";

export interface ToggleOwnProps {
    readonly children: ReactNode;
    /** `lg` is the tall pick button; it is selected with a strong line instead of the accent fill. @default "md" */
    readonly size?: ToggleSize;
    /** Draws a status dot before the label. The dot is decoration, so the label has to carry the meaning. */
    readonly dotTone?: DotTone;
    /** Tints the pressed state with this tone's wash and text colour. */
    readonly tone?: DotTone;
    readonly className?: string;
}

/**
 * `pressed`/`defaultPressed`/`onPressedChange` are Base UI's own
 * controlled/uncontrolled trio for this component (verified against
 * `@base-ui/react/toggle`'s `Toggle.d.ts`) — delegated entirely, never
 * reimplemented here. `value` is the id this toggle answers to inside a
 * `ToggleGroup`; omitted, a `Toggle` still works standalone as a plain
 * two-state button.
 */
export type ToggleProps<Value extends string = string> = ToggleOwnProps & Omit<BaseToggleProps<Value>, "children" | "className">;

const BASE_CLASS =
    "inline-flex items-center justify-center gap-inline-tight border border-border-default px-stack py-inline text-body-strong text-text-primary transition-hover hover:bg-surface-row-hover focus-visible:focus-ring data-[disabled]:opacity-60 data-[disabled]:cursor-not-allowed";

const SIZE_CLASS: Record<ToggleSize, string> = {
    md: "rounded-control",
    lg: "h-(--control-height-lg) rounded-control-large data-[pressed]:border-text-primary data-[pressed]:inset-ring data-[pressed]:inset-ring-text-primary",
};

/** The untinted pressed fill. A `tone` replaces it, so the two never compete in one class list. */
const PRESSED_CLASS: Record<ToggleSize, string> = {
    md: "data-[pressed]:bg-interactive-primary-subtle data-[pressed]:text-interactive-primary-text",
    lg: "data-[pressed]:bg-surface-inset",
};

/** `neutral` has no status colours of its own, so it takes the same pair `Chip` gives it. */
const TINT_CLASS: Record<DotTone, string> = {
    neutral: "data-[pressed]:bg-surface-inset data-[pressed]:text-text-secondary",
    info: "data-[pressed]:bg-status-info-subtle data-[pressed]:text-status-info-text",
    attention: "data-[pressed]:bg-status-attention-subtle data-[pressed]:text-status-attention-text",
    success: "data-[pressed]:bg-status-success-subtle data-[pressed]:text-status-success-text",
    danger: "data-[pressed]:bg-status-danger-subtle data-[pressed]:text-status-danger-text",
    dormant: "data-[pressed]:bg-status-dormant-subtle data-[pressed]:text-status-dormant-text",
};

/**
 * Tier 0 — thin styling wrapper over Base UI's `Toggle` (ADR-031): pressed
 * state, keyboard activation and disabled semantics all come from
 * `@base-ui/react/toggle`, which emits `data-pressed`/`data-disabled`
 * (`ToggleDataAttributes`) rather than classes — this component only maps
 * those attributes onto tokens.
 */
export function Toggle<Value extends string = string>({ children, size = "md", dotTone, tone, className, ...rest }: ToggleProps<Value>) {
    const classNames = [BASE_CLASS, SIZE_CLASS[size], tone ? TINT_CLASS[tone] : PRESSED_CLASS[size], className];

    return (
        <BaseToggle className={classNames.filter(Boolean).join(" ")} {...rest}>
            {dotTone ? <Dot tone={dotTone} /> : null}
            {children}
        </BaseToggle>
    );
}
