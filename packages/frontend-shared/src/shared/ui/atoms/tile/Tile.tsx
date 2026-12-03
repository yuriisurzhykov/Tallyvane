import { useRender } from "@base-ui/react/use-render";
import { mergeProps } from "@base-ui/react/merge-props";

export type TileSize = "sm" | "md" | "lg" | "xl";
export type TileShape = "square" | "circle";
export type TileTone = "neutral" | "strong" | "info" | "attention" | "success" | "danger" | "dormant";

const SIZE_CLASS: Record<TileSize, string> = {
    sm: "h-(--control-height-sm) w-(--control-height-sm) text-caption",
    md: "h-(--control-height-md) w-(--control-height-md) text-body-strong",
    lg: "h-(--ds-component-tile-size-lg) w-(--ds-component-tile-size-lg) text-body-strong",
    xl: "h-(--control-height-lg) w-(--control-height-lg) text-body-strong",
};

const SHAPE_CLASS: Record<TileShape, string> = {
    square: "rounded-control",
    circle: "rounded-pill",
};

const TONE_CLASS: Record<TileTone, string> = {
    neutral: "bg-surface-inset text-text-secondary",
    strong: "bg-interactive-primary text-text-on-accent",
    info: "bg-status-info-subtle text-status-info-text",
    attention: "bg-status-attention-subtle text-status-attention-text",
    success: "bg-status-success-subtle text-status-success-text",
    danger: "bg-status-danger-subtle text-status-danger-text",
    dormant: "bg-status-dormant-subtle text-status-dormant-text",
};

export interface TileOwnProps {
    /** @default "md" */
    readonly size?: TileSize;
    /** @default "square" */
    readonly shape?: TileShape;
    /** @default "neutral" */
    readonly tone?: TileTone;
}

export type TileProps = TileOwnProps & useRender.ComponentProps<"span">;

/**
 * The fixed box in front of a row: an `Icon`, initials or a picture. It has no name of its own. Initials that
 * repeat the name beside them should be hidden by the caller with `aria-hidden`.
 */
export function Tile({ size = "md", shape = "square", tone = "neutral", render, className, ...props }: TileProps) {
    const classNames = [
        "inline-flex shrink-0 items-center justify-center overflow-hidden select-none",
        SIZE_CLASS[size],
        SHAPE_CLASS[shape],
        TONE_CLASS[tone],
        className,
    ].filter(Boolean).join(" ");

    return useRender({ defaultTagName: "span", render, props: mergeProps<"span">({ className: classNames }, props) });
}
