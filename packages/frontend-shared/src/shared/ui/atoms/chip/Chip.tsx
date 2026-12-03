import type { ReactNode } from "react";
import { useRender } from "@base-ui/react/use-render";
import { mergeProps } from "@base-ui/react/merge-props";
import { Dot } from "../dot";

export type ChipTone = "neutral" | "info" | "attention" | "success" | "danger" | "dormant";
export type ChipTreatment = "subtle" | "solid" | "outline";
export type ChipSize = "sm" | "md";
export type ChipShape = "chip" | "pill";

/**
 * Deep fill with light text, the pairing `themes/shared-roles.ts` tunes the status fills for. `neutral` has no
 * status fill, so it borrows the monochrome accent pair, which holds contrast in both themes.
 */
const SOLID_CLASS: Record<ChipTone, string> = {
    neutral: "bg-interactive-primary text-text-on-accent",
    info: "bg-status-info text-text-on-solid",
    attention: "bg-status-attention text-text-on-solid",
    success: "bg-status-success text-text-on-solid",
    danger: "bg-status-danger text-text-on-solid",
    dormant: "bg-status-dormant text-text-on-solid",
};

/** A wash with matching text: a label that sits in a line of content. */
const SUBTLE_CLASS: Record<ChipTone, string> = {
    neutral: "bg-surface-inset text-text-secondary",
    info: "bg-status-info-subtle text-status-info-text",
    attention: "bg-status-attention-subtle text-status-attention-text",
    success: "bg-status-success-subtle text-status-success-text",
    danger: "bg-status-danger-subtle text-status-danger-text",
    dormant: "bg-status-dormant-subtle text-status-dormant-text",
};

/** The wash plus an edge: an object with controls of its own, such as a removable value. */
const OUTLINE_BORDER_CLASS: Record<ChipTone, string> = {
    neutral: "border-border-default",
    info: "border-status-info",
    attention: "border-status-attention",
    success: "border-status-success",
    danger: "border-status-danger",
    dormant: "border-status-dormant",
};

const TREATMENT_CLASS: Record<ChipTreatment, (tone: ChipTone) => string> = {
    subtle: (tone) => SUBTLE_CLASS[tone],
    solid: (tone) => SOLID_CLASS[tone],
    outline: (tone) => `border ${ OUTLINE_BORDER_CLASS[tone] } ${ SUBTLE_CLASS[tone] }`,
};

/** The badge padding is its own component token: tighter than anything a shared spacing role should offer. */
const SIZE_CLASS: Record<ChipSize, string> = {
    sm: "px-(--ds-component-status-badge-padding-x) text-caption",
    md: "px-(--ds-component-status-badge-padding-x) py-(--ds-component-status-badge-padding-y) text-small",
};

const SHAPE_CLASS: Record<ChipShape, string> = {
    chip: "rounded-chip",
    pill: "rounded-(--ds-component-status-badge-radius)",
};

const BASE_CLASS = "inline-flex shrink-0 items-center gap-inline-tight whitespace-nowrap";

export interface ChipOwnProps {
    /** A chip with no tone is unstyled by accident, not by choice, so there is no default. */
    readonly tone: ChipTone;
    /** @default "subtle" */
    readonly treatment?: ChipTreatment;
    /** @default "md" */
    readonly size?: ChipSize;
    /** @default "chip" */
    readonly shape?: ChipShape;
    /** One shared width, for statuses stacked in a column. */
    readonly fixedWidth?: boolean;
    /** A leading dot of the same tone, so the state reads without relying on the wash alone. */
    readonly dot?: boolean;
    readonly children: ReactNode;
}

export type ChipProps = ChipOwnProps & Omit<useRender.ComponentProps<"span">, keyof ChipOwnProps>;

/**
 * The one small labelled shape: a tone, how strongly it is drawn, and its geometry. `Badge`, `Tag` and
 * `ChipButton` are this shape with a role. It has no behaviour; `render` swaps the element when a role needs one.
 */
export function Chip({
    tone,
    treatment = "subtle",
    size = "md",
    shape = "chip",
    fixedWidth = false,
    dot = false,
    children,
    render,
    className,
    ...props
}: ChipProps) {
    const classNames = [
        BASE_CLASS,
        TREATMENT_CLASS[treatment](tone),
        SIZE_CLASS[size],
        SHAPE_CLASS[shape],
        fixedWidth ? "w-(--ds-component-status-badge-fixed-width) justify-center" : undefined,
        className,
    ].filter(Boolean).join(" ");

    return useRender({
        defaultTagName: "span",
        render,
        props: mergeProps<"span">(
            {
                className: classNames,
                children: (
                    <>
                        { dot ? <Dot tone={ tone }/> : null }
                        { children }
                    </>
                ),
            },
            props,
        ),
    });
}
