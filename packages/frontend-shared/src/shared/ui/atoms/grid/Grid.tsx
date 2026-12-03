import type { ReactNode } from "react";
import type { SpacingRole } from "../stack";

export type { SpacingRole };

/** A column count, or one fraction per column: `[2, 1, 1]` is `2fr 1fr 1fr`. */
export type GridColumns = number | readonly [number, ...number[]];

const GAP_CLASS_NAME: Record<SpacingRole, string> = {
    "inline-tight": "gap-inline-tight",
    inline: "gap-inline",
    "stack-tight": "gap-stack-tight",
    stack: "gap-stack",
    "group-gap": "gap-group-gap",
    "section-gap": "gap-section-gap",
};

export interface GridProps {
    /** A count of equal columns, or a ratio with one fraction per column. */
    readonly columns: GridColumns;
    /** No default — forces a deliberate choice of role at every call site. */
    readonly gap: SpacingRole;
    readonly children: ReactNode;
    /** Layout and position only — see `COMPONENTS.md` §11. */
    readonly className?: string;
}

/** A count becomes equal tracks; a ratio becomes one `minmax(0,Nfr)` track per entry. */
function toGridTemplateColumns(columns: GridColumns): string {
    if (typeof columns === "number") {
        return `repeat(${ String(columns) }, minmax(0, 1fr))`;
    }
    return columns.map((fraction) => `minmax(0,${ String(fraction) }fr)`).join(" ");
}

/**
 * Tier 0 — column layout with token gaps.
 *
 * `columns` drives an inline `grid-template-columns`: there is no spacing (or
 * any other) token for a column count or ratio, so unlike `gap` — which
 * must resolve to a registered `gap-<role>` class — this one value is the
 * one acceptable inline style here.
 */
export function Grid({ columns, gap, children, className }: GridProps) {
    return (
        <div
            className={["grid", GAP_CLASS_NAME[gap], className].filter(Boolean).join(" ")}
            style={{ gridTemplateColumns: toGridTemplateColumns(columns) }}
        >
            {children}
        </div>
    );
}
